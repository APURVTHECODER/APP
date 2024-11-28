package com.studymint.adapters;

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.studymint.databinding.ItemMenuBinding
import com.studymint.models.MenuItem
import java.util.Locale
import kotlin.reflect.KFunction1


class MenuAdapter(
    private val context: Context,
    private val onOrderItemViewClicked: KFunction1<String, Unit>,
    private val categoryName: String
) : RecyclerView.Adapter<MenuAdapter.MenuAdapterViewHolder>(), Filterable {
    private lateinit var originalList: ArrayList<MenuItem>
    private lateinit var filteredList: List<MenuItem>
    private val diffUtil = object : DiffUtil.ItemCallback<MenuItem>() {
        override fun areItemsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean {
            return oldItem.title == newItem.title
        }

        override fun areContentsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean {
            return oldItem == newItem
        }

    }
    val differ = AsyncListDiffer(this, diffUtil)
    private var fullList: List<MenuItem> = emptyList() // Hold the complete list

    // Method to set the full list initially
//    fun setItems(items: List<MenuItem>) {
//        fullList = items
//        differ.submitList(items)
//    }
    fun setItems(items: List<MenuItem>) {
        fullList = items
        filteredList = items
        originalList = ArrayList(items) // Initialize originalList here
        differ.submitList(items)
    }


    fun filterItems(selectedCategory: String) {
        filteredList = when (selectedCategory) {
            "School Subjects" -> fullList.filter { it.title == "Middle School" || it.title == "High School" }
            "College Subjects" -> fullList.filter { it.title == "Engineering" || it.title == "Law" || it.title == "Medicine" || it.title == "Humanity" || it.title == "Management" || it.title == "Sciences" } // Adjust this condition based on actual titles
            "Competitive Exams" -> fullList.filter { it.title == "JEE" || it.title == "NEET" || it.title == "CLAT" || it.title == "CAT" || it.title == "UPSC" || it.title == "GMAT/GRE" || it.title == "GATE" || it.title == "TOEFL" || it.title == "DEFENCE" } // Adjust this condition based on actual titles
            "Placement Help" -> fullList.filter { it.title == "DSA/CODING" || it.title == "AI/ML" || it.title == "Full Stack" || it.title == "Data Analytics" || it.title == "Aptitude" || it.title == "Electronics core" } // Adjust this condition based on actual titles
            "Miscellaneous" -> fullList.filter { it.title == "Other" }
            else -> fullList // No filtering
        }
        differ.submitList(filteredList)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuAdapterViewHolder {
        return MenuAdapterViewHolder(
            ItemMenuBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: MenuAdapterViewHolder, position: Int) {
        // Accessing the item directly
        val item = differ.currentList[position]
        holder.binding.apply {
            textViewName.text = item.title

        }

        holder.itemView.setOnClickListener {

            // Perform the onClick action
            onOrderItemViewClicked(item.title)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    // A simplified ViewHolder class for the adapter
    class MenuAdapterViewHolder(val binding: ItemMenuBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val result = FilterResults()
                val query = constraint.toString().trim().uppercase(Locale.getDefault())

                result.values = if (query.isEmpty()) {
                    filteredList // Return original list if no query
                } else {
                    filteredList.filter {
                        it.title?.uppercase(Locale.getDefault())?.contains(query) == true
                    }
                }
                result.count = (result.values as List<*>).size
                return result
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                differ.submitList(results?.values as? List<MenuItem>)
            }
        }
    }

}