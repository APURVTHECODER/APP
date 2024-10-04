    package com.example.salostop.adapters;

    import android.app.DownloadManager
    import android.content.Context
    import android.content.Intent
    import android.graphics.Typeface
    import android.net.Uri
    import android.os.Environment
    import android.util.Log
    import android.view.LayoutInflater
    import android.view.ViewGroup
    import androidx.core.content.ContextCompat
    import androidx.recyclerview.widget.AsyncListDiffer
    import androidx.recyclerview.widget.DiffUtil
    import androidx.recyclerview.widget.RecyclerView
    import com.bumptech.glide.Glide
    import com.example.salostop.PdfViewerActivity
    import com.example.salostop.R
    import com.example.salostop.Utils
    import com.example.salostop.databinding.ItemPokemonBinding
    import com.example.salostop.models.NotesItem
    import com.google.firebase.database.DataSnapshot
    import com.google.firebase.database.DatabaseError
    import com.google.firebase.database.FirebaseDatabase
    import com.google.firebase.database.MutableData
    import com.google.firebase.database.Transaction
    import android.widget.LinearLayout
    import android.widget.EditText
    import android.widget.TextView
    import android.widget.Filter
    import android.widget.Filterable
    import com.example.salostop.FilterProducts
    import java.util.Locale

    class NotesAdapter(private val requireContext: Context, private val categoryName: String) : RecyclerView.Adapter<NotesAdapter.NotesAdapterViewHolder>(),
        Filterable {

        private lateinit var originalList:  ArrayList<NotesItem>
        private val diffUtil = object : DiffUtil.ItemCallback<NotesItem>(){

    override fun areItemsTheSame(oldItem: NotesItem, newItem: NotesItem): Boolean {
        return oldItem.title == newItem.title
    }

    override fun areContentsTheSame(oldItem: NotesItem, newItem: NotesItem): Boolean {
        return oldItem == newItem
    }

        }
    val differ = AsyncListDiffer(this,diffUtil)
        // New method to submit filtered list
        fun submitFilteredList(items: List<NotesItem>) {
//            originalList = ArrayList(items) // Store the complete list for filtering
            val filteredList = items.filter { it.category == categoryName && it.status == "ACCEPTED" }
            originalList = filteredList as ArrayList<NotesItem>
            differ.submitList(filteredList)
        }


        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotesAdapterViewHolder {
        return NotesAdapterViewHolder(ItemPokemonBinding.inflate(LayoutInflater.from(parent.context) , parent, false))
    }

    override fun onBindViewHolder(holder: NotesAdapterViewHolder, position: Int) {
        // Accessing the item directly
        val item = differ.currentList[position]

        holder.binding.apply {
            textViewName.text = item.title
            textViewType1.text = item.category
            textViewType2.text = item.uploadedBy
            likesCount.text = item.likesCount.toString()
            viewCount.text = item.viewCount.toString()
            downloadCount.text = item.downloadCount.toString()
            shareButton.setOnClickListener {
                // Create the sharing intent
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, "Check this out: https://salostop.page.link/MonetizeYourNotes") // Assuming item.link contains the URL
                    type = "text/plain"
                }
                // Start the chooser to let the user select the messaging app
                val chooser = Intent.createChooser(shareIntent, "Share via")
                requireContext.startActivity(chooser)
            }

            Glide.with(imageViewName.context)
                .load(item.imageUrl)
                .circleCrop()
                .into(imageViewName)
        }

        // Handle likes and views
        checkUserLiked(item.uid, item.nid, holder)
        holder.binding.likeButton.setOnClickListener {
            toggleLike(item.nid,   holder,item.uid)
        }
        holder.binding.imageViewName.setOnClickListener {
            showDialog(holder.binding.root.context, item.bio,item.domain,item.linkedin,item.about)
        }
        holder.binding.infoButton.setOnClickListener {
            showDialog(holder.binding.root.context, item.title, item.desc, item.linkedin, item.about)
        }

        holder.binding.downloadButton.setOnClickListener {
            incrementCount("downloadCount", item.nid,item.uid)
            downloadFile(item.downloadUrl,item.type)
        }
        holder.binding.view.setOnClickListener {
            incrementCount("viewCount", item.nid,item.uid)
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


    }
        private fun showDialog(
            context: Context,
            title: String,
            message: String,
            linkedin: String,
            about: String
        ) {
            // Create the AlertDialog builder
            val builder = androidx.appcompat.app.AlertDialog.Builder(context)

            // Create a LinearLayout to hold the dialog's content
            val layout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(32, 32, 32, 32) // Padding for the entire layout
                setBackgroundColor(ContextCompat.getColor(context, R.color.black)) // Set background color
            }

            // Title TextView
            val titleTextView = TextView(context).apply {
                text = title
                textSize = 20f
                setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)) // Use a custom font
                setTextColor(ContextCompat.getColor(context, R.color.white)) // Set text color
                setPadding(0, 0, 0, 16) // Bottom margin for spacing
            }
            layout.addView(titleTextView)

            // Message TextView
            val messageTextView = TextView(context).apply {
                text = message
                textSize = 16f // Slightly larger text size for better readability
                setTextColor(ContextCompat.getColor(context, R.color.white)) // Set text color
                setPadding(0, 0, 0, 16) // Bottom margin for spacing
            }
            layout.addView(messageTextView)

            // EditText field 1
            val editText1 = EditText(context).apply {
                setText(message)
                setPadding(16, 16, 16, 16) // Padding inside the EditText
                setBackgroundColor(ContextCompat.getColor(context, R.color.black)) // Background color
                setTextColor(ContextCompat.getColor(context, R.color.white)) // Text color
            }
            layout.addView(editText1)

            // EditText field 2
            val editText3 = EditText(context).apply {
                setText(about)
                setPadding(16, 16, 16, 16) // Padding inside the EditText
                setBackgroundColor(ContextCompat.getColor(context, R.color.black)) // Background color
                setTextColor(ContextCompat.getColor(context, R.color.white)) // Text color
            }
            layout.addView(editText3)
    // Assuming you're still inside the showDialog function
            val linkTextView = TextView(context).apply {
                text = linkedin // Display text for the link
                setTextColor(ContextCompat.getColor(context, R.color.white)) // Text color
                setPadding(16, 16, 16, 16) // Padding inside the TextView

                // Make the text clickable and open the link
                setOnClickListener {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkedin)) // Assuming 'linkedin' is your URL
                    context.startActivity(intent)
                }

                // Optional: Make it look like a link
                paint.isUnderlineText = true // Underline the text
            }

    // Add the TextView to your layout
            layout.addView(linkTextView)


            // Set the layout to the dialog
            builder.setView(layout)

            // Create the dialog
            val dialog = builder.create()
            // Show the dialog
            dialog.show()
        }
        private fun checkUserLiked(userId: String, noteId: String, holder: NotesAdapterViewHolder) {
            // Reference to the specific note document in Firebase Realtime Database
            val userNoteRef = FirebaseDatabase.getInstance().getReference("Files/$userId/$noteId")

            userNoteRef.get().addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val likedBy = dataSnapshot.child("likedBy").value as? Map<String, Boolean>
                    val isLiked = likedBy?.get(Utils.getCurrentUserId()) == true

                    holder.binding.likeButton.setImageDrawable(
                        ContextCompat.getDrawable(holder.binding.likeButton.context,
                            if (isLiked) R.drawable.ic_liked else R.drawable.ic_unliked)
                    )
                } else {
                    holder.binding.likeButton.setImageDrawable(
                        ContextCompat.getDrawable(holder.binding.likeButton.context, R.drawable.ic_unliked)
                    )
                }
            }.addOnFailureListener {
                holder.binding.likeButton.setImageDrawable(
                    ContextCompat.getDrawable(holder.binding.likeButton.context, R.drawable.ic_unliked)
                )
            }
        }

        private fun toggleLike(noteId: String, holder: NotesAdapterViewHolder, userId: String) {
            // Reference to the specific note document
            val userNoteRef = FirebaseDatabase.getInstance().getReference("Files/$userId/$noteId")

            userNoteRef.get().addOnSuccessListener { dataSnapshot ->
                if (dataSnapshot.exists()) {
                    val likedBy = dataSnapshot.child("likedBy").value as? Map<String, Boolean>
                    val isLiked = likedBy?.containsKey(Utils.getCurrentUserId()) == true

                    if (isLiked) {
                        // Unliking
                        decrementLikeCount(userId, noteId)
                        userNoteRef.child("likedBy").child(Utils.getCurrentUserId()).removeValue().addOnCompleteListener {
                            holder.binding.likeButton.setImageDrawable(
                                ContextCompat.getDrawable(holder.binding.likeButton.context, R.drawable.ic_unliked)
                            )
                        }
                    } else {
                        // Liking
                        userNoteRef.child("likedBy").child(Utils.getCurrentUserId()).setValue(true)
                        incrementLikeCount(userId, noteId) // Increment the like count
                        holder.binding.likeButton.setImageDrawable(
                            ContextCompat.getDrawable(holder.binding.likeButton.context, R.drawable.ic_liked)
                        )
                    }
                } else {
                    // If the document does not exist, create it
                    val newNoteData = hashMapOf("likedBy" to hashMapOf(Utils.getCurrentUserId() to true), "likesCount" to 1)
                    userNoteRef.setValue(newNoteData)
                    holder.binding.likeButton.setImageDrawable(
                        ContextCompat.getDrawable(holder.binding.likeButton.context, R.drawable.ic_liked)
                    )
                }
            }.addOnFailureListener { e ->
                Utils.showToast(requireContext, "Error toggling like: $e")
                println("Error: $e")
            }
        }

        private fun incrementLikeCount(userId: String, noteId: String) {
            // Reference to the specific note document
            val userNoteRef = FirebaseDatabase.getInstance().getReference("Files/$userId/$noteId")

            userNoteRef.child("likesCount").runTransaction(object : Transaction.Handler {
                override fun doTransaction(mutableData: MutableData): Transaction.Result {
                    val currentLikesCount = mutableData.getValue(Long::class.java) ?: 0
                    mutableData.value = currentLikesCount + 1
                    return Transaction.success(mutableData)
                }

                override fun onComplete(databaseError: DatabaseError?, committed: Boolean, currentData: DataSnapshot?) {
                    if (committed) {
                        Utils.showToast(requireContext, "Like count incremented successfully")
                    } else {
                        Utils.showToast(requireContext, "Failed to increment likes: $databaseError")
                        println("Error: $databaseError")
                    }
                }
            })
        }
        private fun decrementLikeCount(userId: String, noteId: String) {
            // Reference to the specific note document
            val userNoteRef = FirebaseDatabase.getInstance().getReference("Files/$userId/$noteId")

            userNoteRef.child("likesCount").runTransaction(object : Transaction.Handler {
                override fun doTransaction(mutableData: MutableData): Transaction.Result {
                    val currentLikesCount = mutableData.getValue(Long::class.java) ?: 0
                    mutableData.value = if (currentLikesCount > 0) currentLikesCount - 1 else 0 // Prevent going below zero
                    return Transaction.success(mutableData)
                }

                override fun onComplete(databaseError: DatabaseError?, committed: Boolean, currentData: DataSnapshot?) {
                    if (committed) {
                        Utils.showToast(requireContext, "Like count decremented successfully")
                    } else {
                        Utils.showToast(requireContext, "Failed to decrement likes: $databaseError")
                        println("Error: $databaseError")
                    }
                }
            })
        }









        private fun incrementCount(countType: String, noteId: String,uid: String) {
            val database = FirebaseDatabase.getInstance().getReference("Files/$uid/$noteId")

            database.child(countType).runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentCount: MutableData): Transaction.Result {
                    val count = currentCount.value as Long? ?: 0L // Ensure to treat it as Long
                    currentCount.value = count + 1
                    return Transaction.success(currentCount)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {
                    if (error != null) {
                        Utils.showToast(requireContext, "Error updating count: ${error.message}")
                    }
                }
            })
        }





        override fun getItemCount(): Int{
            return differ.currentList.size
        }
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
        private fun downloadFile(url: String,type: String) {
            // Implement the download logic as described earlier
            var types=""
            if(type=="IMAGE"){
                types="jpeg"
            }
            else{
                types="pdf"
            }
            val request = DownloadManager.Request(Uri.parse(url))
            request.setTitle("Downloading File")
            request.setDescription("File is downloading...")
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                "MoNoteize.$types"
            )

            val downloadManager = requireContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)

            Utils.showToast(requireContext,"Download started")







            val database = FirebaseDatabase.getInstance().getReference("AllUsers/Users/${Utils.getCurrentUserId()}")
            database.child("downloadCount").runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentCount: MutableData): Transaction.Result {
                    val count = currentCount.value as Long? ?: 0
                    currentCount.value = count + 1
                    return Transaction.success(currentCount)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {

                }

            })










        }

    // A simplified ViewHolder class for the adapter
    class NotesAdapterViewHolder(val binding: ItemPokemonBinding) : RecyclerView.ViewHolder(binding.root)

    }
