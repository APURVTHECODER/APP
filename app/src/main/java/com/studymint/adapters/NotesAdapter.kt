package com.studymint.adapters;

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Environment
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.studymint.LoadAd
import com.studymint.PdfViewerActivity
import com.studymint.R
import com.studymint.Utils
import com.studymint.databinding.ItemPokemonBinding
import com.studymint.models.NotesItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class NotesAdapter(
    private val requireContext: Context,
    private val categoryName: String,
    private val adLoader: LoadAd
) : RecyclerView.Adapter<NotesAdapter.NotesAdapterViewHolder>(),
    Filterable {

    private lateinit var originalList: ArrayList<NotesItem>

    private val diffUtil = object : DiffUtil.ItemCallback<NotesItem>() {

        override fun areItemsTheSame(oldItem: NotesItem, newItem: NotesItem): Boolean {
            return oldItem.nid == newItem.nid
        }

        override fun areContentsTheSame(oldItem: NotesItem, newItem: NotesItem): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, diffUtil)

    // New method to submit filtered list
    private var debounceJob: Job? = null

    fun submitFilteredList(items: List<NotesItem>) {
        debounceJob?.cancel() // Cancel any previous debounce job

        debounceJob = CoroutineScope(Dispatchers.Main).launch {
            delay(100) // Optional delay to wait for the final data to settle (adjust time as needed)

            // Step 1: Filter the items based on the category and status
            val filteredList =
                items.filter { it.category == categoryName && it.status == "ACCEPTED" }
            val matchingItem = items.find { it.category == categoryName }

            // Step 2: Show a toast message if no matching item is found
            if (matchingItem == null) {
                Utils.showToast(
                    requireContext,
                    "Nothing found in this category be the first one and help others!!"
                )
            }

            // Step 3: Update the original list
            originalList = filteredList as ArrayList<NotesItem>

            // Step 4: Sort the filtered list by download count and view count (descending)
            val sortedList = filteredList.sortedWith(
                compareByDescending<NotesItem> { it.downloadCount }
                    .thenByDescending { it.viewCount }
//                    .thenByDescending { it.likesCount }
            )

            // Step 5: Submit the sorted list to the differ
            differ.submitList(sortedList)
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotesAdapterViewHolder {
        return NotesAdapterViewHolder(
            ItemPokemonBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    fun sortByDownloadsAndViews() {
        val sortedList = originalList.sortedWith(
            compareByDescending<NotesItem> { it.downloadCount }
                .thenByDescending { it.viewCount }
        )
        differ.submitList(sortedList)
    }

    override fun onBindViewHolder(holder: NotesAdapterViewHolder, position: Int) {
        // Accessing the item directly
        val item = differ.currentList[position]
        holder.binding.apply {
            textViewName.text = item.title
//            textViewType1.text = item.category
            textViewType2.text = item.uploadedBy
            // Function to format the number as "K" if greater than 1000
            fun formatNumber(number: Long): String {
                return when {
                    number >= 1_000_000 -> {
                        // For numbers greater than or equal to 1 million, format with "M"
                        val formattedNumber =
                            (number / 100_000).toFloat() / 10 // Keep one digit after the decimal
                        "${formattedNumber}M"
                    }

                    number >= 1_000 -> {
                        // For numbers greater than or equal to 1 thousand, format with "K"
                        val formattedNumber =
                            (number / 100).toFloat() / 10 // Keep one digit after the decimal
                        "${formattedNumber}K"
                    }

                    else -> {
                        // For numbers less than 1000, return the number as is
                        number.toString()
                    }
                }
            }

            likesCount.text = formatNumber(item.likesCount)
            viewCount.text = formatNumber(item.viewCount)
            downloadCount.text = formatNumber(item.downloadCount)
            shareButton.setOnClickListener {
                // Create the sharing intent
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Checkout Category: " + categoryName + "\n" +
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
            if (item.profileVerificationStatus == "VERIFIED") {
                Glide.with(imageViewName.context)
                    .load(item.imageUrl)
                    .circleCrop()
                    .into(imageViewName)
            } else {
                Glide.with(imageViewName.context)
                    .load(R.drawable.usernewprofiles)  // Replace with your drawable resource ID
                    .circleCrop()
                    .into(imageViewName)
            }

        }
        checkUserLiked(item.uid, item.nid, holder)
        holder.binding.likeButton.setOnClickListener {
            toggleLike(item.nid, holder, item.uid)
        }
        holder.binding.imageViewName.setOnClickListener {
            if (item.profileVerificationStatus == "VERIFIED") {
                showDialog(
                    holder.binding.root.context,
                    item.bio,
                    item.uploadedBy,
                    item.linkedin,
                    item.about
                )
            } else {
                showDialog(
                    holder.binding.root.context,
                    "Studymint_User",
                    "Unknown",
                    "",
                    ""
                )
//                Utils.showToast(holder.binding.root.context, "Profile not verified")
            }

        }
        holder.binding.infoButton.setOnClickListener {
            showDialogOther(
                holder.binding.root.context,
                item.title,
                item.category,
                item.desc,
                item.nid
            )
        }
// Variable to track the last click time
        var lastClickTime: Long = 0

        holder.binding.downloadButton.setOnClickListener {
            // Get the current time
            val currentTime = System.currentTimeMillis()

            // Check if the button is clicked again within 2.5 seconds (2500 ms)
            if (currentTime - lastClickTime >= 5000) {
                // If it's been more than 2.5 seconds since the last click, proceed
                lastClickTime = currentTime // Update the last click time

                // Load the ad and wait until it is completed before starting the download
                adLoader.loadAd {
                    // Ad is completed (either dismissed or failed to show), now proceed with the download
                    incrementCount("downloadCount", item.nid, item.uid)
                    incrementCount("totalDownloadCount", item.nid, item.uid)
                    incrementCount("earnings", item.nid, item.uid)
                    downloadFile(item.downloadUrl, item.type)
                }
            }
        }


// Variable to track the last click time
        var lastClickTime2: Long = 0

        holder.binding.view.setOnClickListener {
            // Get the current time
            val currentTime = System.currentTimeMillis()

            // Check if the button is clicked again within 2.5 seconds (2500 ms)
            if (currentTime - lastClickTime2 >= 5000) {
                // If it's been more than 2.5 seconds since the last click, proceed
                lastClickTime2 = currentTime // Update the last click time

                adLoader.loadAd {
                    incrementCount("viewCount", item.nid, item.uid)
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
                            return@loadAd
                        }
                    }
                    requireContext.startActivity(intent)
                }
            }
        }

    }

    private fun showDialogOther(
        context: Context,
        title: String,
        message: String,
        linkedin: String,
        about: String
    ) {
        // Create the AlertDialog builder
        val builder = androidx.appcompat.app.AlertDialog.Builder(context)
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32) // Padding for the entire layout
            setBackgroundColor(getDialogBackgroundColor(context)) // Set background color dynamically based on theme
        }
        val titleTextView = TextView(context).apply {
            text = "Title - $title"
            textSize = 20f
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)) // Use a custom font
            setTextColor(getTitleTextColor(context)) // Set text color dynamically based on theme
            setPadding(16, 16, 16, 16) // Padding for spacing
        }
        layout.addView(titleTextView)
        val messageTextView = TextView(context).apply {
            text = "Category - $message"
            textSize = 16f // Slightly larger text size for better readability
            setTextColor(getTextColor(context)) // Set text color dynamically based on theme
            setPadding(16, 16, 16, 16) // Padding for spacing
        }
        layout.addView(messageTextView)
        val messageTextView2 = TextView(context).apply {
            text = "About - $linkedin"
            textSize = 16f // Slightly larger text size for better readability
            setTextColor(getTextColor(context)) // Set text color dynamically based on theme
            setPadding(16, 16, 16, 16) // Padding for spacing
        }
        layout.addView(messageTextView2)
        val messageTextView3 = TextView(context).apply {
            text = "NotesID - $about"
            textSize = 16f // Slightly larger text size for better readability
            setTextColor(getTextColor(context)) // Set text color dynamically based on theme
            setPadding(16, 16, 16, 16) // Padding for spacing
        }
        layout.addView(messageTextView3)
        builder.setView(layout)
        val dialog = builder.create()
        dialog.show()
    }

    @SuppressLint("SetTextI18n")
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
            setPadding(32, 32, 32, 32) // Padding for the entire layout
            setBackgroundColor(getDialogBackgroundColor(context)) // Set background color dynamically based on theme
        }
        val titleTextView = TextView(context).apply {
            text = title
            textSize = 20f
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD)) // Use a custom font
            setTextColor(getTitleTextColor(context)) // Set text color dynamically based on theme
            setPadding(16, 16, 16, 16) // Padding for spacing
        }
        layout.addView(titleTextView)
        val messageTextView = TextView(context).apply {
            text = "Name - $message"
            textSize = 16f // Slightly larger text size for better readability
            setTextColor(getTextColor(context)) // Set text color dynamically based on theme
            setPadding(16, 16, 16, 16) // Padding for spacing
        }
        layout.addView(messageTextView)
        if (about.isNotEmpty()) {
            val messageTextView2 = TextView(context).apply {
                text = "Bio - $about"
                textSize = 16f // Slightly larger text size for better readability
                setTextColor(getTextColor(context)) // Set text color dynamically based on theme
                setPadding(16, 16, 16, 16) // Padding for spacing
            }
            layout.addView(messageTextView2)
        }
        if (linkedin.isNotEmpty() && Patterns.WEB_URL.matcher(linkedin).matches()) {

            val linkTextView = TextView(context).apply {
                val fullText = "Follow me - $linkedin"
                val spannable = SpannableString(fullText)
                spannable.setSpan(
                    ForegroundColorSpan(getTextColor(context)), // Use the appropriate color for text
                    0, "Follow me - ".length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                val linkStartIndex = "Follow me - ".length
                val linkEndIndex = fullText.length
                spannable.setSpan(
                    ForegroundColorSpan(getLinkTextColor(context)), // Use the link color dynamically
                    linkStartIndex, linkEndIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                spannable.setSpan(object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        // Open the URL when clicked
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkedin))
                        context.startActivity(intent)
                    }
                }, linkStartIndex, linkEndIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                spannable.setSpan(
                    UnderlineSpan(),
                    linkStartIndex,
                    linkEndIndex,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                text = spannable
                setPadding(16, 16, 16, 16)
                movementMethod =
                    LinkMovementMethod.getInstance() // Ensure that links work in the TextView
            }
            layout.addView(linkTextView)
        }
        builder.setView(layout)
        val dialog = builder.create()
        dialog.show()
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

    private fun getTextColor(context: Context): Int {
        return if (isDarkMode(context)) {
            ContextCompat.getColor(context, R.color.dialog_text_dark) // White text for dark mode
        } else {
            ContextCompat.getColor(context, R.color.dialog_text_light) // Black text for light mode
        }
    }

    private fun getLinkTextColor(context: Context): Int {
        return if (isDarkMode(context)) {
            ContextCompat.getColor(context, R.color.dialog_link_dark) // Lighter blue for dark mode
        } else {
            ContextCompat.getColor(
                context,
                R.color.dialog_link_light
            ) // Standard blue for light mode
        }
    }

    // Helper function to check if the device is in dark mode
    private fun isDarkMode(context: Context): Boolean {
        return (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    private fun checkUserLiked(userId: String, noteId: String, holder: NotesAdapterViewHolder) {
        // Reference to the specific note document in Firebase Realtime Database
        val userNoteRef = FirebaseDatabase.getInstance().getReference("Files/$userId/$noteId")

        userNoteRef.get().addOnSuccessListener { dataSnapshot ->
            if (dataSnapshot.exists()) {
                val likedBy = dataSnapshot.child("likedBy").value as? Map<String, Boolean>
                val isLiked = likedBy?.get(Utils.getCurrentUserId()) == true

                holder.binding.likeButton.setImageDrawable(
                    ContextCompat.getDrawable(
                        holder.binding.likeButton.context,
                        if (isLiked) R.drawable.ic_liked else R.drawable.ic_unliked
                    )
                )
            } else {
                holder.binding.likeButton.setImageDrawable(
                    ContextCompat.getDrawable(
                        holder.binding.likeButton.context,
                        R.drawable.ic_unliked
                    )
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
                    userNoteRef.child("likedBy").child(Utils.getCurrentUserId()).removeValue()
                        .addOnCompleteListener {
                            holder.binding.likeButton.setImageDrawable(
                                ContextCompat.getDrawable(
                                    holder.binding.likeButton.context,
                                    R.drawable.ic_unliked
                                )
                            )
                        }
                } else {
                    // Liking
                    userNoteRef.child("likedBy").child(Utils.getCurrentUserId()).setValue(true)
                    incrementLikeCount(userId, noteId) // Increment the like count
                    holder.binding.likeButton.setImageDrawable(
                        ContextCompat.getDrawable(
                            holder.binding.likeButton.context,
                            R.drawable.ic_liked
                        )
                    )
                }
            } else {
                // If the document does not exist, create it
                val newNoteData = hashMapOf(
                    "likedBy" to hashMapOf(Utils.getCurrentUserId() to true),
                    "likesCount" to 1
                )
                userNoteRef.setValue(newNoteData)
                holder.binding.likeButton.setImageDrawable(
                    ContextCompat.getDrawable(
                        holder.binding.likeButton.context,
                        R.drawable.ic_liked
                    )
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

            override fun onComplete(
                databaseError: DatabaseError?,
                committed: Boolean,
                currentData: DataSnapshot?
            ) {
                if (committed) {
//                        Utils.showToast(requireContext, "Like count incremented successfully")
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
                mutableData.value =
                    if (currentLikesCount > 0) currentLikesCount - 1 else 0 // Prevent going below zero
                return Transaction.success(mutableData)
            }

            override fun onComplete(
                databaseError: DatabaseError?,
                committed: Boolean,
                currentData: DataSnapshot?
            ) {
                if (committed) {
//                        Utils.showToast(requireContext, "Like count decremented successfully")
                } else {
                    Utils.showToast(requireContext, "Failed to decrement likes: $databaseError")
                    println("Error: $databaseError")
                }
            }
        })
    }

    private fun incrementCount(countType: String, noteId: String, uid: String) {
        val database = if (countType == "earnings" || countType == "totalDownloadCount") {
            FirebaseDatabase.getInstance().getReference("AllUsers/Users/$uid/")
        } else {
            FirebaseDatabase.getInstance().getReference("Files/$uid/$noteId")
        }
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

    override fun getItemCount(): Int {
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
                                it.category?.uppercase(Locale.getDefault())
                                    ?.contains(query) == true ||
                                it.uploadedBy?.uppercase(Locale.getDefault())
                                    ?.contains(query) == true ||
                                it.type?.uppercase(Locale.getDefault())
                                    ?.contains(query) == true ||
                                it.nid?.uppercase(Locale.getDefault())?.contains(query) == true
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

    private fun downloadFile(url: String, type: String) {
        // Implement the download logic as described earlier
        var types = ""
        if (type == "IMAGE") {
            types = "jpeg"
        } else {
            types = "pdf"
        }
        val request = DownloadManager.Request(Uri.parse(url))
        request.setTitle("Downloading File")
        request.setDescription("File is downloading...")
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            "MoNoteize.$types"
        )

        val downloadManager =
            requireContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)
        Utils.showToast(requireContext, "Download started")
        val database = FirebaseDatabase.getInstance()
            .getReference("AllUsers/Users/${Utils.getCurrentUserId()}")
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

    class NotesAdapterViewHolder(val binding: ItemPokemonBinding) :
        RecyclerView.ViewHolder(binding.root)
}
