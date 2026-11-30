package com.example.finaltext.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finaltext.R
import com.example.finaltext.data.Book
import com.example.finaltext.databinding.ItemBookBinding

class BookAdapter(
    private var books: List<Book>,
    private val onItemClick: (Book) -> Unit,
    private val onFavoriteClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    class BookViewHolder(val binding: ItemBookBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]
        holder.binding.tvTitle.text = book.title
        holder.binding.tvAuthor.text = "作者: ${book.author}"
        holder.binding.tvPrice.text = "NT$${book.price}"
        holder.binding.tvDepartment.text = book.department
        holder.binding.tvConditionBadge.text = book.condition
        holder.binding.tvSeller.text = "賣家: ${book.sellerId}"

        val favIconRes = if (book.isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        holder.binding.btnFavorite.setImageResource(favIconRes)

        holder.binding.root.setOnClickListener { onItemClick(book) }
        holder.binding.btnFavorite.setOnClickListener { onFavoriteClick(book) }
    }

    override fun getItemCount(): Int = books.size

    fun updateList(newList: List<Book>) {
        books = newList
        notifyDataSetChanged()
    }
}
