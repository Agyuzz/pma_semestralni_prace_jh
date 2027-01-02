package com.example.pma_jh_sp_servisni_knizka.ui.common

import androidx.fragment.app.Fragment
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import java.time.LocalDate

// Kalendář počítá v milisekundách, my ve dnech
private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L

/**
 * Otevře kalendář. Budoucí dny nejdou vybrat.
 * "Fragment." před názvem = funkci může zavolat kterýkoli fragment.
 */
fun Fragment.showDatePicker(
    titleRes: Int,
    selected: LocalDate,
    onPicked: (LocalDate) -> Unit
) {
    val onlyPast = CalendarConstraints.Builder()
        .setValidator(DateValidatorPointBackward.now())
        .build()

    val picker = MaterialDatePicker.Builder.datePicker()
        .setTitleText(titleRes)
        .setSelection(selected.toEpochDay() * MILLIS_PER_DAY)
        .setCalendarConstraints(onlyPast)
        .build()

    // Zavolá se po potvrzení, předá vybraný den
    picker.addOnPositiveButtonClickListener { millis ->
        onPicked(LocalDate.ofEpochDay(millis / MILLIS_PER_DAY))
    }
    picker.show(childFragmentManager, "date_picker")
}