package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unknown.akhada.models.Equipment

class EquipmentListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_equipment_list, container, false)

        val rvEquipments = view.findViewById<RecyclerView>(R.id.rvEquipments)
        rvEquipments.layoutManager = LinearLayoutManager(requireContext())
        
        val equipmentList = listOf(
            Equipment(1, "Dumbbells", android.R.drawable.ic_menu_gallery),
            Equipment(2, "Barbell", android.R.drawable.ic_menu_gallery),
            Equipment(3, "Treadmill", android.R.drawable.ic_menu_gallery),
            Equipment(4, "Bench Press", android.R.drawable.ic_menu_gallery),
            Equipment(5, "Pull-up Bar", android.R.drawable.ic_menu_gallery)
        )

        rvEquipments.adapter = EquipmentAdapter(equipmentList)

        return view
    }
}
