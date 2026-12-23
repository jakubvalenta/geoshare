package page.ooooo.geoshare.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import page.ooooo.geoshare.data.cache.ConversionCache
import page.ooooo.geoshare.data.cache.DefaultConversionCache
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
    val results = mutableMapOf<String, ParseResult.Success>()

    override suspend fun match(source: String): ParseResult.Success? = results[source]

    override suspend fun store(source: String, result: ParseResult.Success) {
        results[source] = result
    }
}
