package com.studymint.adapters

import android.app.AlertDialog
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
import com.studymint.PdfViewerActivity
import com.studymint.R
import com.studymint.Utils
import com.studymint.databinding.ItemListStatusBinding
import com.studymint.models.NotesItem
import java.util.Locale

class StatusAdapter(
    private val requireContext: Context,
    private val deleteClickListener: (NotesItem) -> Unit
) : RecyclerView.Adapter<StatusAdapter.StatusAdapterViewHolder>(),
    Filterable {
    private lateinit var originalList: ArrayList<NotesItem>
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
        val filteredList = items.filter { it.uid == Utils.getCurrentUserId() }
        originalList = filteredList as ArrayList<NotesItem>
        differ.submitList(filteredList)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatusAdapterViewHolder {
        return StatusAdapterViewHolder(
            ItemListStatusBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: StatusAdapterViewHolder, position: Int) {
        val item = differ.currentList[position]

        holder.binding.apply {
            tvTitle.text = item.title
            tvDesc.text = item.category
            tvStatus.text = item.status


            tvInfo.setOnClickListener {
                showDialog(
                    holder.binding.root.context,
                    item.title,
                    item.category,
                    item.desc,
                    item.nid
                )
            }
            shareButton.setOnClickListener {
                // Create the sharing intent
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Checkout Category: " + item.category + "\n" +
                                "My Name is: " + item.uploadedBy + "\n" +
                                "My Notes Title is: " + item.title + "\n" +
                                "Check this out: https://salostop.page.link/MonetizeYourNotes\n"
                    )
                    // Assuming item.link contains the URL

                    type = "text/plain"
                }
                // Start the chooser to let the user select the messaging app
                val chooser = Intent.createChooser(shareIntent, "Share via")
                requireContext.startActivity(chooser)
            }
            holder.binding.watch.setOnClickListener {
                val fileType = item.type // Get the type of the file from the item
                val pdfUrl = item.downloadUrl // Get the actual URL
                val intent = Intent(requireContext, PdfViewerActivity::class.java)

                when (fileType) {
                    "PDF" -> {
                        // It's a PDF URL
                        intent.putExtra("FILE_TYPE", "PDF")
                        intent.putExtra("FILE_URL", pdfUrl)
                    }

                    "IMAGE" -> {
                        // It's an image URL
                        intent.putExtra("FILE_TYPE", "IMAGE")
                        intent.putExtra("FILE_URL", pdfUrl)
                    }

                    else -> {
                        // Handle unsupported file types if necessary
                        Utils.showToast(requireContext, "Unsupported file type, sorry")
                        return@setOnClickListener
                    }

                }

                requireContext.startActivity(intent)
            }
            delete.setOnClickListener {
                // Show the confirmation dialog
                val builder = AlertDialog.Builder(requireContext)
                builder.setTitle("Warning")
                    .setMessage("Be cautious, this will be deleted permanently and cannot be restored by any means.")
                    .setCancelable(false) // Prevent dialog from being dismissed by tapping outside

                    // "Yes" button - delete the note
                    .setPositiveButton("Yes") { dialog, _ ->
                        deleteClickListener(item)  // Invoke the delete function
                        dialog.dismiss()  // Dismiss the dialog
                    }

                    // "No" button - just close the dialog
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()  // Just close the dialog, no action taken
                    }

                // Show the dialog
                builder.create().show()
            }

        }
    }

    private fun showDialog(
        context: Context,
        title: String,
        message: String,
        linkedin: String,
        about: String
    ) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(context)

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(getDialogBackgroundColor(context))
        }

        val titleTextView = TextView(context).apply {
            text = "Title of my notes is $title"
            textSize = 20f
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(getTitleTextColor(context))
            setPadding(16, 16, 16, 16)
        }
        layout.addView(titleTextView)

        val messageTextView = TextView(context).apply {
            text = "Category - $message"
            textSize = 16f
            setTextColor(getTitleTextColor(context))
            setPadding(16, 16, 16, 16)
        }
        layout.addView(messageTextView)
        val messageTextView2 = TextView(context).apply {
            text = "About - $linkedin"
            textSize = 16f
            setTextColor(getTitleTextColor(context))
            setPadding(16, 16, 16, 16)
        }
        layout.addView(messageTextView2)

        builder.setView(layout)
        builder.create().show()
    }

    private fun getDialogBackgroundColor(context: Context): Int {
        return if (isDarkMode(context)) {
            ContextCompat.getColor(
                context,
                R.color.dialog_background_dark
            ) // Dark background for dark mode
        } else {
            ContextCompat.getColor(
                context,
                R.color.dialog_background_light
            ) // Light background for light mode
        }
    }

    private fun getTitleTextColor(context: Context): Int {
        return if (isDarkMode(context)) {
            ContextCompat.getColor(context, R.color.dialog_text_dark) // White text for dark mode
        } else {
            ContextCompat.getColor(context, R.color.dialog_text_light) // Black text for light mode
        }
    }

    private fun isDarkMode(context: Context): Boolean {
        return (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    private fun downloadFile(url: String, type: String) {
        val request = DownloadManager.Request(Uri.parse(url))
        request.setTitle("Downloading File")
        request.setDescription("File is downloading...")
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            "MoNoteize.${type.lowercase()}"
        )

        val downloadManager =
            requireContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)

        Utils.showToast(requireContext, "Download started")
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    class StatusAdapterViewHolder(val binding: ItemListStatusBinding) :
        RecyclerView.ViewHolder(binding.root)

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
                                it.category?.uppercase(Locale.getDefault())
                                    ?.contains(query) == true ||
                                it.uploadedBy?.uppercase(Locale.getDefault())
                                    ?.contains(query) == true ||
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
