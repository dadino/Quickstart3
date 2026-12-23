package com.dadino.quickstart3.sample.scenarios.classic

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.ui.adapters.BaseHolder
import com.dadino.quickstart3.ui.adapters.BaseSpinnerAdapter
import com.dadino.quickstart3.ui.widgets.LoadingSpinner
import com.dadino.quickstart3.ui.widgets.LoadingSpinnerEvent
import io.reactivex.Observable

class PersonSpinner(context: Context, attrs: AttributeSet) : LoadingSpinner<Person, PersonSpinnerAdapter>(context, attrs) {

	init {
		adapter = PersonSpinnerAdapter()
	}

	override fun interactionEvents(): Observable<Event> = super.interactionEvents().map { event ->
		when (event) {
			is LoadingSpinnerEvent.OnItemSelected -> ClassicEvent.OnPersonSelected(selectedItem?.id)
			else                                  -> event
		}
	}
}

class PersonSpinnerAdapter : BaseSpinnerAdapter<Person, PersonHolder>() {

	override fun getItemId(position: Int): Long = getItem(position).id

	override fun modifyDropDownView(view: View): View = view.apply {
		val padding = resources.getDimensionPixelSize(R.dimen._16dp)
		setPadding(padding, padding, padding, padding)
	}

	override fun createHolder(convertView: View) = PersonHolder(convertView)

	override fun inflateView(inflater: LayoutInflater, parent: ViewGroup): View = inflater.inflate(R.layout.item_person, parent, false)
}

class PersonHolder(view: View) : BaseHolder<Person>(view) {

	private val name: TextView by lazy { view.findViewById(R.id.person_name) }

	override fun bindItem(item: Person, position: Int) {
		name.text = item.name
	}

	override fun interactionEvents(): Observable<Event> = Observable.empty()
}
