package ru.sablina.appstudentsrecordbook.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.sablina.appstudentsrecordbook.SubjectsActivity
import ru.sablina.appstudentsrecordbook.data.Subject
import ru.sablina.appstudentsrecordbook.databinding.ItemSubjectBinding

class SubjectsAdapter(
    private var subjects: List<Subject>,
    private val onItemClick: (Subject) -> Unit
) : RecyclerView.Adapter<SubjectsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = subjects[position]
        holder.bind(subject)

        holder.itemView.setOnClickListener {
            onItemClick(subject)
            if (holder.itemView.context is SubjectsActivity) {
                (holder.itemView.context as SubjectsActivity).setSelectedSubject(subject.id)
            }
        }
    }

    override fun getItemCount(): Int = subjects.size

    fun updateList(newList: List<Subject>) {
        subjects = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemSubjectBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(subject: Subject) {
            binding.tvSubjectName.text = subject.name
            binding.tvTeacher.text = subject.teacher
            binding.tvGradeType.text = subject.gradeType
            binding.tvGrade.text = subject.grade
        }
    }
}