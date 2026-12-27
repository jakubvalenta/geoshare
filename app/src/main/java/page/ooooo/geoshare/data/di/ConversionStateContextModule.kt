package page.ooooo.geoshare.data.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import page.ooooo.geoshare.data.InputRepository
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.cache.ConversionCache
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.state.ConversionStateContext
import page.ooooo.geoshare.data.uri.UriQuote

/**
 * Injects [ConversionStateContext] into a view model.
 *
 * Notice that it uses the [ViewModelScoped] scope, so that it gets destroyed when finishing the activity. If we used
 * the [SingletonComponent] scope, then re-opening the app would load an old conversion state context while the other
 * state would be reset.
 */
@Module
@InstallIn(ViewModelComponent::class)
object ConversionStateContextModule {

    @Provides
    @ViewModelScoped
    fun provideConversionStateContext(
        @ApplicationContext context: Context,
        cache: ConversionCache,
        inputRepository: InputRepository,
        log: Log,
        uriQuote: UriQuote,
        userPreferenceRepository: UserPreferenceRepository,
    ): ConversionStateContext =
        ConversionStateContext(
            cache = cache,
            inputRepository = inputRepository,
            resources = context.resources,
            userPreferenceRepository = userPreferenceRepository,
            log = log,
            uriQuote = uriQuote,
        )
}
