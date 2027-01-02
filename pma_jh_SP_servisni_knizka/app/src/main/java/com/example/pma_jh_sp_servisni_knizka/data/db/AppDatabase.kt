package com.example.pma_jh_sp_servisni_knizka.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.pma_jh_sp_servisni_knizka.data.dao.CarDao
import com.example.pma_jh_sp_servisni_knizka.data.dao.DamageRecordDao
import com.example.pma_jh_sp_servisni_knizka.data.dao.ServiceItemDao
import com.example.pma_jh_sp_servisni_knizka.data.dao.ServiceRecordDao
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord

/**
 * Databáze aplikace: seznam tabulek a přístup k jejich DAO.
 * Třída je abstraktní, skutečný kód vygeneruje Room.
 */
@Database(
    entities = [
        Car::class,
        ServiceItem::class,
        ServiceRecord::class,
        DamageRecord::class
    ],
    version = 1,          // zvyšuje se při změně tabulek
    exportSchema = true   // uloží popis tabulek do složky app/schemas
)
@TypeConverters(Converters::class) // zapne náš převod data
abstract class AppDatabase : RoomDatabase() {
    abstract fun carDao(): CarDao
    abstract fun serviceItemDao(): ServiceItemDao
    abstract fun serviceRecordDao(): ServiceRecordDao
    abstract fun damageRecordDao(): DamageRecordDao
}