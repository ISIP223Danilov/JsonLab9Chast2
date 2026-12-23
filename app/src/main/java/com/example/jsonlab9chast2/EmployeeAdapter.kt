package com.example.jsonlab9chast2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EmployeeAdapter(
    private var items: List<Employee>
) : RecyclerView.Adapter<EmployeeAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvFullName: TextView = view.findViewById(R.id.tvFullName)
        val tvSalary: TextView = view.findViewById(R.id.tvSalary)
        val tvDepartment: TextView = view.findViewById(R.id.tvDepartment)
        val tvSkills: TextView = view.findViewById(R.id.tvSkills)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = items[position]
        holder.tvFullName.text = e.fullName
        holder.tvSalary.text =
            "Зарплата: ${e.salary} ₽" + if (e.remote) "  (удалённо)" else "  (в офисе)"
        holder.tvDepartment.text =
            "Отдел: ${e.department.title} (этаж ${e.department.floor})"
        holder.tvSkills.text =
            "Навыки (${e.skills.size}): ${e.skills.joinToString(", ")}"
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<Employee>) {
        items = newItems
        notifyDataSetChanged()
    }
}