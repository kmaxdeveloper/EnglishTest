package uz.kmax.englishtest.data.adapter

import android.view.View
import uz.kmax.base.recycleview.BaseRecycleViewDU
import uz.kmax.englishtest.data.extension.ImageLoader
import uz.kmax.englishtest.databinding.ItemReadingBookBinding
import uz.kmax.tarixtest.domain.models.main.BaseBookData

class ReadingBookListAdapter : BaseRecycleViewDU<ItemReadingBookBinding, BaseBookData>(
    ItemReadingBookBinding::inflate
) {
    override fun areContentsTheSame(
        oldItem: BaseBookData,
        newItem: BaseBookData
    ) = oldItem.bookName == newItem.bookName

    override fun areItemsTheSame(
        oldItem: BaseBookData,
        newItem: BaseBookData
    ) = oldItem == newItem

    override fun bind(
        binding: ItemReadingBookBinding,
        item: BaseBookData,
        positon : Int
    ) {
        binding.bookName.text = item.bookName
        binding.bookTitle.text = item.bookTitle
        binding.bookSize.text = "Book Size : ${item.bookSize}"
        binding.bookRelease.text = "Book Release : ${item.bookRelease}"
        if (item.bookVisibility == 1) {
            binding.contentNewOld.visibility = View.VISIBLE
        } else {
            binding.contentNewOld.visibility = View.INVISIBLE
        }

        binding.bookLayout.setOnClickListener {
            sendData(item)
        }

        ImageLoader.loadImage("Content/ReadingBooks/BookCover/",item.bookLocation){
            binding.itemImage.setImageBitmap(it)
        }
    }
}