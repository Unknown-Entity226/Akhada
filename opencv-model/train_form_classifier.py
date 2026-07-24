"""
================================================================================
 AKHADA - Form Classifier Training (on synthetic bootstrap dataset)
================================================================================
Trains a lightweight per-frame "good_form" vs "bad_form" classifier on the
angle/ratio features produced by workout_engine.py + generate_synthetic_dataset.py.

This is a REAL trained model -- the honesty caveat is about the TRAINING DATA
being synthetic, not the training process. Say so plainly in your report:
"Form classifier trained on a synthetic bootstrap dataset (see
generate_synthetic_dataset.py); to be fine-tuned on real labeled session data
as users log workouts."

Trains one classifier per exercise (squat / pushup / bicep_curl / plank), since
each has different feature relevance (e.g. knee_ankle_ratio only matters for squats).

Outputs:
    models/<exercise>_form_clf.joblib   (trained sklearn Pipeline)
    training_report.txt                 (accuracy, confusion matrix, feature importance)
================================================================================
"""

import os
import joblib
import numpy as np
import pandas as pd
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.impute import SimpleImputer
from sklearn.preprocessing import StandardScaler
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix

DATA_PATH = "akhada_synthetic_dataset.csv"
MODEL_DIR = "models"
REPORT_PATH = "training_report.txt"

FEATURES_BY_EXERCISE = {
    "squat": ["primary_angle", "torso_angle", "knee_ankle_ratio"],
    "pushup": ["primary_angle", "torso_angle"],
    "bicep_curl": ["primary_angle", "torso_angle"],
    "plank": ["primary_angle"],  # primary_angle holds spine_angle for plank rows
}


def train_one_exercise(df, exercise, report_lines):
    sub = df[df.exercise == exercise].copy()
    feature_cols = FEATURES_BY_EXERCISE[exercise]
    X = sub[feature_cols]
    y = (sub["label"] == "good_form").astype(int)  # 1 = good_form, 0 = bad_form

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.25, random_state=42, stratify=y
    )

    pipeline = Pipeline([
        ("impute", SimpleImputer(strategy="mean")),
        ("scale", StandardScaler()),
        ("clf", RandomForestClassifier(n_estimators=150, max_depth=6, random_state=42)),
    ])
    pipeline.fit(X_train, y_train)

    y_pred = pipeline.predict(X_test)
    acc = accuracy_score(y_test, y_pred)
    cm = confusion_matrix(y_test, y_pred)
    report = classification_report(y_test, y_pred, target_names=["bad_form", "good_form"])

    importances = pipeline.named_steps["clf"].feature_importances_
    importance_lines = "\n".join(
        f"    {col}: {imp:.3f}" for col, imp in sorted(
            zip(feature_cols, importances), key=lambda x: -x[1]
        )
    )

    report_lines.append(f"\n{'=' * 60}\nEXERCISE: {exercise}\n{'=' * 60}")
    report_lines.append(f"Train/test rows: {len(X_train)} / {len(X_test)}")
    report_lines.append(f"Test accuracy: {acc:.4f}")
    report_lines.append(f"Confusion matrix [[TN, FP], [FN, TP]] (0=bad_form, 1=good_form):\n{cm}")
    report_lines.append(f"Classification report:\n{report}")
    report_lines.append(f"Feature importances:\n{importance_lines}")

    os.makedirs(MODEL_DIR, exist_ok=True)
    model_path = os.path.join(MODEL_DIR, f"{exercise}_form_clf.joblib")
    joblib.dump({"pipeline": pipeline, "features": feature_cols}, model_path)
    print(f"[{exercise}] accuracy={acc:.4f}  -> saved {model_path}")

    return acc


def main():
    df = pd.read_csv(DATA_PATH)
    report_lines = [
        "AKHADA FORM CLASSIFIER - TRAINING REPORT",
        "Dataset: SYNTHETIC bootstrap data (see generate_synthetic_dataset.py)",
        f"Total rows: {len(df)}",
    ]

    accuracies = {}
    for exercise in FEATURES_BY_EXERCISE:
        if exercise in df.exercise.unique():
            accuracies[exercise] = train_one_exercise(df, exercise, report_lines)

    with open(REPORT_PATH, "w") as f:
        f.write("\n".join(report_lines))

    print(f"\nFull report written to {REPORT_PATH}")
    print("Summary:", accuracies)


if __name__ == "__main__":
    main()
