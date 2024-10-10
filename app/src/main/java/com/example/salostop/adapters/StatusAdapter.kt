package com.example.salostop.adapters;

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Environment
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.ItemListStatusBinding
import com.example.salostop.models.NotesItem
import java.util.Locale

class StatusAdapter(private val requireContext: Context) : RecyclerView.Adapter<StatusAdapter.StatusAdapterViewHolder>(),
    Filterable {
    private lateinit var originalList:  ArrayList<NotesItem>
    private val diffUtil = object : DiffUtil.ItemCallback<NotesItem>() {
        override fun areItemsTheSame(oldItem: NotesItem, newItem: NotesItem): Boolean {
            return oldItem.title == newItem.title
        }

        override fun areContentsTheSame(oldItem: NotesItem, newItem: NotesItem): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffUtil)

    fun submitFilteredList(items: List<NotesItem>) {
        val filteredList = items.filter { it.uid == Utils.getCurrentUserId()}
        originalList = filteredList as ArrayList<NotesItem>
        differ.submitList(filteredList)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatusAdapterViewHolder {
        return StatusAdapterViewHolder(ItemListStatusBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: StatusAdapterViewHolder, position: Int) {
        val item = differ.currentList[position]

        holder.binding.apply {
            tvTitle.text = item.title
            tvDesc.text = item.category
            tvStatus.text = item.status


            tvInfo.setOnClickListener {
                showDialog(holder.binding.root.context, item.title, item.desc, item.linkedin, item.about)
            }

        }
    }

    private fun showDialog(context: Context, title: String, message: String, linkedin: String, about: String) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(context)

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(ContextCompat.getColor(context, R.color.black))
        }

        val titleTextView = TextView(context).apply {
            text = title
            textSize = 20f
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(ContextCompat.getColor(context, R.color.white))
            setPadding(0, 0, 0, 16)
        }
        layout.addView(titleTextView)

        val messageTextView = TextView(context).apply {
            text = message
            textSize = 16f
            setTextColor(ContextCompat.getColor(context, R.color.white))
            setPadding(0, 0, 0, 16)
        }
        layout.addView(messageTextView)

        val linkTextView = TextView(context).apply {
            text = linkedin
            setTextColor(ContextCompat.getColor(context, R.color.white))
            setPadding(16, 16, 16, 16)
            paint.isUnderlineText = true
            setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkedin))
                context.startActivity(intent)
            }
        }
        layout.addView(linkTextView)

        builder.setView(layout)
        builder.create().show()
    }

    private fun downloadFile(url: String, type: String) {
        val request = DownloadManager.Request(Uri.parse(url))
        request.setTitle("Downloading File")
        request.setDescription("File is downloading...")
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "MoNoteize.${type.lowercase()}")

        val downloadManager = requireContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)

        Utils.showToast(requireContext, "Download started")
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    class StatusAdapterViewHolder(val binding: ItemListStatusBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val result = FilterResults()
                val query = constraint.toString().trim().uppercase(Locale.getDefault())

                result.values = if (query.isEmpty()) {
                    originalList // Return original list if no query
                } else {
                    originalList.filter {
                        it.title?.uppercase(Locale.getDefault())?.contains(query) == true ||
                                it.category?.uppercase(Locale.getDefault())?.contains(query) == true ||
                                it.uploadedBy?.uppercase(Locale.getDefault())?.contains(query) == true ||
                                it.type?.uppercase(Locale.getDefault())?.contains(query) == true
                    }
                }
                result.count = (result.values as List<*>).size
                return result
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                differ.submitList(results?.values as? List<NotesItem>)
            }
        }
    }
}
