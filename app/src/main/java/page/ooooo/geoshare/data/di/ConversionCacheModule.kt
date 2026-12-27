package page.ooooo.geoshare.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import page.ooooo.geoshare.data.cache.ConversionCache
import page.ooooo.geoshare.data.cache.DefaultConversionCache
import page.ooooo.geoshare.data.inputs.InputId
import page.ooooo.geoshare.data.inputs.ParseResult
import javax.inject.Singleton

@Suppress("unused")
@Module
@InstallIn(SingletonComponent::class)
interface ConversionCacheModule {

    @Singleton
    @Binds
    fun bindConversionCache(
        conversionCache: DefaultConversionCache,
    ): ConversionCache
}

class FakeConversionCache : ConversionCache {
    private val results = mutableMapOf<String, ParseResult.Success>()

    override suspend fun get(source: String, inputId: InputId): ParseResult.Success? = results[getKey(source, inputId)]

    override suspend fun set(source: String, inputId: InputId, result: ParseResult.Success) {
        results[getKey(source, inputId)] = result
    }
}
