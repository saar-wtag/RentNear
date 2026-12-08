package com.example.rentnear.di

import android.content.Context
import androidx.room.Room
import com.example.rentnear.data.locals.AccountDao
import com.example.rentnear.data.locals.RentNearDataBase
import com.example.rentnear.data.locals.property.FavouriteDao
import com.example.rentnear.data.locals.property.SamplePropertyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RentNearDataBase{
        return Room.databaseBuilder(
            context, RentNearDataBase::class.java, "rentnear.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    @Provides
    @Singleton
    fun ProvideAccountDao(database: RentNearDataBase): AccountDao{
        return database.accountDao
    }

    @Provides
    @Singleton
    fun ProvideSamplePropertyDao(database: RentNearDataBase): SamplePropertyDao{
        return database.samplePropertyDao
    }

    @Provides
    @Singleton
    fun ProvdeFavouriteDao(database: RentNearDataBase): FavouriteDao{
        return database.favouriteDao
    }
}
