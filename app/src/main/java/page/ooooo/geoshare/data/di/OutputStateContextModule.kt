package page.ooooo.geoshare.data.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import page.ooooo.geoshare.data.LinkRepository
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.billing.Billing
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.state.OutputStateContext

@Module
@InstallIn(ViewModelComponent::class)
object OutputStateContextModule {

    @Provides
    @ViewModelScoped
    fun provideOutputStateContext(
        @ApplicationContext context: Context,
        billing: Billing,
        coordinateConverter: CoordinateConverter,
        linkRepository: LinkRepository,
        log: Log,
        userPreferenceRepository: UserPreferenceRepository,
    ): OutputStateContext =
        OutputStateContext(
            billing = billing,
            context = context,
            coordinateConverter = coordinateConverter,
            linkRepository = linkRepository,
            log = log,
            userPreferenceRepository = userPreferenceRepository,
        )
}
