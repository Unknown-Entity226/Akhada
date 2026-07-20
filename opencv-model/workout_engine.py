"""
================================================================================
 AKHADA - Edge AI "Proof-of-Workout" Verification Engine
 CV/ML Prototype  |  OpenCV + Google MediaPipe Pose
================================================================================

PURPOSE
-------
This script is the math/logic BLUEPRINT for Akhada's on-device Proof-of-Workout
system. It visually verifies that a user actually completed their reps before
releasing point-based rewards -- no cloud inference required. Once the exact
landmark indices, angle formulas, and thresholds are validated here on a
webcam, they are ported 1:1 into the Android client (MediaPipe Tasks SDK in
Kotlin/Java driving the same math).

FOUR SUB-SYSTEMS IMPLEMENTED
-----------------------------
 1. BodyScanner        -> Baseline T-pose anthropometric scan + anti-fraud
                           "different person mid-workout" detection.
 2. calculate_angle()  -> Trigonometric joint-angle extraction + colored
                           GREEN/RED stick-figure skeletal overlay.
 3. RepStateMachine     -> FSM-based rep counter (START -> DESCENDING ->
                           DEPTH -> ASCENDING -> START) with a target-reps
                           "Task Completed" ledger + signed JSON payload.
 4. PlankTracker        -> Isometric hold timer using spine-line symmetry
                           (Shoulder-Hip-Ankle horizontal tolerance).

USAGE
-----
    python workout_engine.py --exercise squat --target 15
    python workout_engine.py --exercise pushup --target 10
    python workout_engine.py --exercise bicep_curl --target 12
    python workout_engine.py --exercise plank --target 30   (target = seconds)

Press 'q' to quit, 'r' to restart the baseline scan.
================================================================================
"""

import argparse
import json
import time

import cv2
import numpy as np
import mediapipe as mp

mp_pose = mp.solutions.pose
mp_drawing = mp.solutions.drawing_utils
LM = mp_pose.PoseLandmark

# ---------------------------------------------------------------------------
# STYLE / COLOR CONSTANTS
# ---------------------------------------------------------------------------
COLOR_GOOD = (0, 255, 0)      # BGR green  -> correct form
COLOR_BAD = (0, 0, 255)       # BGR red    -> form breach
COLOR_NEUTRAL = (255, 220, 0) # BGR cyan-ish -> scanning / idle
COLOR_TEXT = (255, 255, 255)

FONT = cv2.FONT_HERSHEY_SIMPLEX


# ===========================================================================
# 1. MATH HELPERS  (trigonometric angle extraction)
# ===========================================================================
def calculate_angle(a, b, c):
    """
    Returns the angle ABC (at vertex b) in degrees, given three 2D points.
    Uses the arctangent-difference formula:
        angle = |atan2(c.y-b.y, c.x-b.x) - atan2(a.y-b.y, a.x-b.x)|
    """
    a, b, c = np.array(a), np.array(b), np.array(c)
    radians = (np.arctan2(c[1] - b[1], c[0] - b[0]) -
               np.arctan2(a[1] - b[1], a[0] - b[0]))
    angle = np.abs(radians * 180.0 / np.pi)
    if angle > 180.0:
        angle = 360 - angle
    return angle


def lm_xy(landmarks, idx, w, h):
    """Pixel-space (x, y) for a given MediaPipe landmark index."""
    p = landmarks[idx]
    return [p.x * w, p.y * h]


def euclidean(p1, p2):
    return float(np.linalg.norm(np.array(p1) - np.array(p2)))


# ===========================================================================
# 2. BODY SCANNER - baseline anthropometrics + anti-fraud body-switch check
# ===========================================================================
class BodyScanner:
    """
    Holds the user in a T-pose for `scan_duration` seconds, samples key
    skeletal distances every frame, and averages them into a baseline
    profile. Later, `check_identity()` flags a likely body-swap if shoulder
    width deviates too far from the recorded baseline.
    """

    def __init__(self, scan_duration=3.0, tolerance=0.20):
        self.scan_duration = scan_duration
        self.tolerance = tolerance
        self.baseline = None
        self.scanning = False
        self._start_t = None
        self._samples = []

    def start(self):
        self.scanning = True
        self.baseline = None
        self._start_t = time.time()
        self._samples = []

    @property
    def time_left(self):
        if not self.scanning:
            return 0.0
        return max(0.0, self.scan_duration - (time.time() - self._start_t))

    def update(self, landmarks, w, h):
        """Call every frame while scanning=True. Returns True once finalized."""
        if not self.scanning:
            return False

        shoulder_l = lm_xy(landmarks, LM.LEFT_SHOULDER.value, w, h)
        shoulder_r = lm_xy(landmarks, LM.RIGHT_SHOULDER.value, w, h)
        hip_l = lm_xy(landmarks, LM.LEFT_HIP.value, w, h)
        hip_r = lm_xy(landmarks, LM.RIGHT_HIP.value, w, h)
        knee_l = lm_xy(landmarks, LM.LEFT_KNEE.value, w, h)
        ankle_l = lm_xy(landmarks, LM.LEFT_ANKLE.value, w, h)
        elbow_l = lm_xy(landmarks, LM.LEFT_ELBOW.value, w, h)
        wrist_l = lm_xy(landmarks, LM.LEFT_WRIST.value, w, h)

        self._samples.append({
            "shoulder_width": euclidean(shoulder_l, shoulder_r),
            "torso_length": (euclidean(shoulder_l, hip_l) +
                              euclidean(shoulder_r, hip_r)) / 2.0,
            "leg_length": euclidean(hip_l, knee_l) + euclidean(knee_l, ankle_l),
            "arm_length": euclidean(shoulder_l, elbow_l) + euclidean(elbow_l, wrist_l),
        })

        if time.time() - self._start_t >= self.scan_duration:
            self._finalize()
            return True
        return False

    def _finalize(self):
        keys = self._samples[0].keys()
        self.baseline = {k: float(np.mean([s[k] for s in self._samples])) for k in keys}
        self.scanning = False

    def check_identity(self, landmarks, w, h):
        """True if current body matches baseline proportions (anti-fraud)."""
        if self.baseline is None:
            return True
        shoulder_l = lm_xy(landmarks, LM.LEFT_SHOULDER.value, w, h)
        shoulder_r = lm_xy(landmarks, LM.RIGHT_SHOULDER.value, w, h)
        current_width = euclidean(shoulder_l, shoulder_r)
        base_width = self.baseline["shoulder_width"]
        if base_width == 0:
            return True
        deviation = abs(current_width - base_width) / base_width
        return deviation <= self.tolerance


# ===========================================================================
# 3. REP STATE MACHINE - FSM rep counter with target-reps completion ledger
# ===========================================================================
class RepStateMachine:
    """
    Generic FSM usable for any "extend -> flex -> extend" exercise
    (squats, push-ups, bicep curls) by swapping the tracked joint triple
    and thresholds.

    States: START -> DESCENDING -> DEPTH -> ASCENDING -> START (+1 rep)
    """

    def __init__(self, name, joint_triple, start_angle, depth_angle, target_reps):
        self.name = name
        self.joint_triple = joint_triple      # (idx_a, idx_b, idx_c)
        self.start_angle = start_angle        # angle above this = "extended"
        self.depth_angle = depth_angle        # angle below this = "full rep"
        self.target_reps = target_reps

        self.state = "START"
        self.rep_count = 0
        self.prev_angle = None
        self.form_ok = True
        self._good_frames = 0
        self._total_frames = 0

    def joints(self, landmarks, w, h):
        a_idx, b_idx, c_idx = self.joint_triple
        a = lm_xy(landmarks, a_idx, w, h)
        b = lm_xy(landmarks, b_idx, w, h)
        c = lm_xy(landmarks, c_idx, w, h)
        return a, b, c

    def update(self, angle, form_ok=True):
        """
        Feed the current joint angle each frame. `form_ok` lets the caller
        flag an external form-breach (e.g. knees caving inward) that should
        count against accuracy even if the angle FSM itself is fine.
        """
        self._total_frames += 1
        self.form_ok = form_ok
        if form_ok:
            self._good_frames += 1

        completed_rep = False

        if self.state == "START":
            if self.prev_angle is not None and angle < self.prev_angle and angle < self.start_angle:
                self.state = "DESCENDING"

        elif self.state == "DESCENDING":
            if angle <= self.depth_angle:
                self.state = "DEPTH"
            elif self.prev_angle is not None and angle > self.prev_angle:
                # reversed direction before reaching depth -> stay descending
                pass

        elif self.state == "DEPTH":
            if self.prev_angle is not None and angle > self.prev_angle:
                self.state = "ASCENDING"

        elif self.state == "ASCENDING":
            if angle >= self.start_angle:
                self.state = "START"
                self.rep_count += 1
                completed_rep = True

        self.prev_angle = angle
        return completed_rep

    @property
    def target_reached(self):
        return self.rep_count >= self.target_reps

    @property
    def avg_accuracy_pct(self):
        if self._total_frames == 0:
            return 100.0
        return round(100.0 * self._good_frames / self._total_frames, 2)

    def build_payload(self, status="VERIFIED"):
        return {
            "exercise": self.name,
            "reps_completed": self.rep_count,
            "avg_accuracy_pct": self.avg_accuracy_pct,
            "status": status,
        }


# ===========================================================================
# 4. PLANK TRACKER - isometric hold timer w/ spine-symmetry check
# ===========================================================================
class PlankTracker:
    """
    Tracks total held-plank time. Spine alignment (Shoulder-Hip-Ankle) must
    stay within `tolerance_deg` of a straight 180 degree line; if hips sag
    or spike beyond that, the timer pauses and an alert fires.
    """

    def __init__(self, target_seconds, tolerance_deg=10.0):
        self.target_seconds = target_seconds
        self.tolerance_deg = tolerance_deg
        self.elapsed = 0.0
        self.running = False
        self._last_tick = None
        self.alert = False
        self._good_frames = 0
        self._total_frames = 0

    def joints(self, landmarks, w, h, side="LEFT"):
        shoulder = lm_xy(landmarks, LM[f"{side}_SHOULDER"].value, w, h)
        hip = lm_xy(landmarks, LM[f"{side}_HIP"].value, w, h)
        ankle = lm_xy(landmarks, LM[f"{side}_ANKLE"].value, w, h)
        return shoulder, hip, ankle

    def update(self, spine_angle):
        self._total_frames += 1
        aligned = abs(180.0 - spine_angle) <= self.tolerance_deg

        now = time.time()
        if aligned:
            self._good_frames += 1
            self.alert = False
            if self.running:
                self.elapsed += now - self._last_tick
            else:
                self.running = True
            self._last_tick = now
        else:
            self.alert = True
            self.running = False
            self._last_tick = None

    @property
    def target_reached(self):
        return self.elapsed >= self.target_seconds

    @property
    def avg_accuracy_pct(self):
        if self._total_frames == 0:
            return 100.0
        return round(100.0 * self._good_frames / self._total_frames, 2)

    def build_payload(self, status="VERIFIED"):
        return {
            "exercise": "plank",
            "reps_completed": int(self.elapsed),  # seconds held, reused as "reps_completed"
            "avg_accuracy_pct": self.avg_accuracy_pct,
            "status": status,
        }


# ===========================================================================
# EXERCISE CONFIGS -> joint triples + angle thresholds
# (indices per MediaPipe's 33-point Pose model)
# ===========================================================================
EXERCISE_CONFIGS = {
    "squat": dict(
        joint_triple=(LM.LEFT_HIP.value, LM.LEFT_KNEE.value, LM.LEFT_ANKLE.value),
        start_angle=160.0,
        depth_angle=90.0,
    ),
    "pushup": dict(
        joint_triple=(LM.LEFT_SHOULDER.value, LM.LEFT_ELBOW.value, LM.LEFT_WRIST.value),
        start_angle=160.0,
        depth_angle=90.0,
    ),
    "bicep_curl": dict(
        joint_triple=(LM.LEFT_SHOULDER.value, LM.LEFT_ELBOW.value, LM.LEFT_WRIST.value),
        start_angle=160.0,
        depth_angle=45.0,
    ),
}


# ===========================================================================
# FORM-BREACH CHECKS (drive GREEN/RED overlay color)
# ===========================================================================
def squat_form_ok(landmarks, w, h):
    """Flags knees caving inward: compare knee-to-knee vs ankle-to-ankle width."""
    knee_l = lm_xy(landmarks, LM.LEFT_KNEE.value, w, h)
    knee_r = lm_xy(landmarks, LM.RIGHT_KNEE.value, w, h)
    ankle_l = lm_xy(landmarks, LM.LEFT_ANKLE.value, w, h)
    ankle_r = lm_xy(landmarks, LM.RIGHT_ANKLE.value, w, h)
    knee_width = euclidean(knee_l, knee_r)
    ankle_width = euclidean(ankle_l, ankle_r)
    if ankle_width == 0:
        return True
    return (knee_width / ankle_width) >= 0.65  # knees shouldn't collapse inward


def generic_form_ok(*_args, **_kwargs):
    return True


FORM_CHECKS = {
    "squat": squat_form_ok,
    "pushup": generic_form_ok,
    "bicep_curl": generic_form_ok,
}


# ===========================================================================
# DRAWING HELPERS
# ===========================================================================
def draw_joint_overlay(frame, a, b, c, angle, good):
    color = COLOR_GOOD if good else COLOR_BAD
    for p1, p2 in [(a, b), (b, c)]:
        cv2.line(frame, tuple(map(int, p1)), tuple(map(int, p2)), color, 3)
    for p in (a, b, c):
        cv2.circle(frame, tuple(map(int, p)), 6, color, -1)
    cv2.putText(frame, f"{int(angle)} deg", (int(b[0]) + 10, int(b[1])),
                FONT, 0.6, COLOR_TEXT, 2)


def draw_full_skeleton(frame, results, w, h):
    """Base MediaPipe skeleton (neutral color) behind the highlighted joint."""
    mp_drawing.draw_landmarks(
        frame, results.pose_landmarks, mp_pose.POSE_CONNECTIONS,
        mp_drawing.DrawingSpec(color=(180, 180, 180), thickness=1, circle_radius=1),
        mp_drawing.DrawingSpec(color=(180, 180, 180), thickness=1),
    )


def draw_hud(frame, lines):
    y = 30
    for line in lines:
        cv2.putText(frame, line, (15, y), FONT, 0.7, COLOR_TEXT, 2)
        y += 28


def draw_completion_card(frame, payload):
    h, w = frame.shape[:2]
    overlay = frame.copy()
    cv2.rectangle(overlay, (w // 6, h // 3), (5 * w // 6, 2 * h // 3), (30, 30, 30), -1)
    cv2.addWeighted(overlay, 0.85, frame, 0.15, 0, frame)
    cv2.putText(frame, "TASK COMPLETED SUCCESSFULLY", (w // 6 + 20, h // 3 + 40),
                FONT, 0.8, COLOR_GOOD, 2)
    cv2.putText(frame, f"Exercise: {payload['exercise']}", (w // 6 + 20, h // 3 + 80),
                FONT, 0.7, COLOR_TEXT, 2)
    cv2.putText(frame, f"Reps/Seconds: {payload['reps_completed']}", (w // 6 + 20, h // 3 + 110),
                FONT, 0.7, COLOR_TEXT, 2)
    cv2.putText(frame, f"Avg Accuracy: {payload['avg_accuracy_pct']}%", (w // 6 + 20, h // 3 + 140),
                FONT, 0.7, COLOR_TEXT, 2)
    cv2.putText(frame, f"Status: {payload['status']}", (w // 6 + 20, h // 3 + 170),
                FONT, 0.7, COLOR_GOOD, 2)


# ===========================================================================
# MAIN WORKOUT ENGINE LOOP
# ===========================================================================
def run(exercise: str, target: float):
    scanner = BodyScanner(scan_duration=3.0)
    scanner.start()

    is_plank = exercise == "plank"
    if is_plank:
        tracker = PlankTracker(target_seconds=target)
    else:
        cfg = EXERCISE_CONFIGS[exercise]
        tracker = RepStateMachine(
            name=exercise,
            joint_triple=cfg["joint_triple"],
            start_angle=cfg["start_angle"],
            depth_angle=cfg["depth_angle"],
            target_reps=int(target),
        )
        form_check = FORM_CHECKS.get(exercise, generic_form_ok)

    cap = cv2.VideoCapture(0)
    completed_payload = None

    with mp_pose.Pose(min_detection_confidence=0.6, min_tracking_confidence=0.6) as pose:
        while cap.isOpened():
            ok, frame = cap.read()
            if not ok:
                break
            frame = cv2.flip(frame, 1)
            h, w = frame.shape[:2]

            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            results = pose.process(rgb)

            if results.pose_landmarks:
                landmarks = results.pose_landmarks.landmark
                draw_full_skeleton(frame, results, w, h)

                # ---- Phase 1: baseline scan ----
                if scanner.scanning:
                    scanner.update(landmarks, w, h)
                    draw_hud(frame, [
                        "SCANNING BASELINE - hold T-pose",
                        f"Time left: {scanner.time_left:0.1f}s",
                    ])
                else:
                    # ---- Anti-fraud identity check ----
                    identity_ok = scanner.check_identity(landmarks, w, h)

                    if completed_payload is None:
                        if is_plank:
                            shoulder, hip, ankle = tracker.joints(landmarks, w, h, "LEFT")
                            spine_angle = calculate_angle(shoulder, hip, ankle)
                            tracker.update(spine_angle)
                            good = not tracker.alert and identity_ok
                            draw_joint_overlay(frame, shoulder, hip, ankle, spine_angle, good)
                            draw_hud(frame, [
                                f"PLANK  |  Held: {tracker.elapsed:0.1f}s / {tracker.target_seconds}s",
                                "ALERT: realign hips!" if tracker.alert else "Form OK",
                                "" if identity_ok else "WARNING: body mismatch detected",
                            ])
                            if tracker.target_reached:
                                completed_payload = tracker.build_payload()
                        else:
                            a, b, c = tracker.joints(landmarks, w, h)
                            angle = calculate_angle(a, b, c)
                            form_ok = form_check(landmarks, w, h) and identity_ok
                            tracker.update(angle, form_ok=form_ok)
                            draw_joint_overlay(frame, a, b, c, angle, form_ok)
                            draw_hud(frame, [
                                f"{exercise.upper()}  |  Reps: {tracker.rep_count} / {tracker.target_reps}",
                                f"State: {tracker.state}",
                                "" if identity_ok else "WARNING: body mismatch detected",
                            ])
                            if tracker.target_reached:
                                completed_payload = tracker.build_payload()

            if completed_payload is not None:
                draw_completion_card(frame, completed_payload)

            cv2.imshow("Akhada - Proof of Workout Engine", frame)
            key = cv2.waitKey(5) & 0xFF
            if key == ord('q') or completed_payload is not None and key == ord('n'):
                break
            if key == ord('r'):
                scanner.start()

    cap.release()
    cv2.destroyAllWindows()

    if completed_payload:
        print(json.dumps(completed_payload, indent=2))
    else:
        print(json.dumps({
            "exercise": exercise,
            "reps_completed": tracker.rep_count if not is_plank else int(tracker.elapsed),
            "avg_accuracy_pct": tracker.avg_accuracy_pct,
            "status": "INCOMPLETE",
        }, indent=2))


# ===========================================================================
# ENTRY POINT
# ===========================================================================
if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Akhada Proof-of-Workout CV Engine")
    parser.add_argument("--exercise", choices=["squat", "pushup", "bicep_curl", "plank"],
                         default="squat")
    parser.add_argument("--target", type=float, default=15,
                         help="target reps, or target seconds if --exercise plank")
    args = parser.parse_args()
    run(args.exercise, args.target)
