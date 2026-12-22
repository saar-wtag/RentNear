package com.example.rentnear.di

import android.content.Context
import androidx.room.Room
import com.example.rentnear.data.locals.RentNearDataBase
import com.example.rentnear.data.locals.account.AccountDao
import com.example.rentnear.data.locals.library.draft.DraftDao
import com.example.rentnear.data.locals.library.favourites.FavouriteDao
import com.example.rentnear.data.locals.property.PropertyDao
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
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): RentNearDataBase =
        Room
            .databaseBuilder(
                context,
                RentNearDataBase::class.java,
                "rentnear.db",
            ).fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    @Singleton
    fun ProvideAccountDao(database: RentNearDataBase): AccountDao = database.accountDao

    @Provides
    @Singleton
    fun ProvidePropertyDao(database: RentNearDataBase): PropertyDao = database.propertyDao

    @Provides
    @Singleton
    fun ProvdeFavouriteDao(database: RentNearDataBase): FavouriteDao = database.favouriteDao

    @Provides
    @Singleton
    fun provideDraftDao( database: RentNearDataBase ): DraftDao{
        return database.draftDao
    }

}
