    package com.example.salostop

    import com.example.salostop.adapters.NotesAdapter
    import com.example.salostop.models.NotesItem
    import java.util.Locale

    class FilterProducts (
        private val adapter : NotesAdapter,
        private val filter : ArrayList<NotesItem>

        ) : android.widget.Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val result = FilterResults()

                if (!constraint.isNullOrEmpty()) {
                    val filterList = ArrayList<NotesItem>()
                    val query = constraint.toString().trim().uppercase(Locale.getDefault()).split(" ")

                    for (product in filter) {
                        if (query.any {
                                product.title?.uppercase(Locale.getDefault())?.contains(it) == true ||
                                product.category?.uppercase(Locale.getDefault())?.contains(it) == true ||
                                product.uploadedBy?.toString()?.uppercase(Locale.getDefault())?.contains(it) == true ||
                                product.type?.uppercase(Locale.getDefault())?.contains(it) == true
                            }) {
                            filterList.add(product)
                        }
                    }

                    result.values = filterList
                    result.count = filterList.size
                }
                else {
                    result.values = filter
                    result.count = filter.size
                }

                return result
            }

        override fun publishResults(p0: CharSequence?, result: FilterResults?) {
            // Ensure result is not null before casting
            val filteredList = result?.values as? List<NotesItem> ?: return
            adapter.differ.submitList(filteredList)
        }

    }
