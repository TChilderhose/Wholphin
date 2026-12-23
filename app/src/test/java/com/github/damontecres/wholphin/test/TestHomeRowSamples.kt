package com.github.damontecres.wholphin.test

import com.github.damontecres.wholphin.data.model.HomeGetItemsFilter
import com.github.damontecres.wholphin.data.model.BaseItem
import com.github.damontecres.wholphin.data.model.HomeRowConfig
import com.github.damontecres.wholphin.data.model.HomeRowViewOptions
import com.github.damontecres.wholphin.data.model.KeyValueEntry
import com.github.damontecres.wholphin.preferences.PrefContentScale
import com.github.damontecres.wholphin.services.HomeSettingsService
import com.github.damontecres.wholphin.ui.AspectRatio
import com.github.damontecres.wholphin.ui.components.ViewOptionImageType
import com.github.damontecres.wholphin.ui.data.SortAndDirection
import com.github.damontecres.wholphin.ui.main.HomeCardLabels
import com.github.damontecres.wholphin.ui.main.homeCardCornerText
import com.github.damontecres.wholphin.ui.main.homeCardLabels
import io.mockk.mockk
import kotlinx.serialization.json.Json
import org.jellyfin.sdk.model.UUID
import org.jellyfin.sdk.model.api.BaseItemKind
import org.jellyfin.sdk.model.api.BaseItemDto
import org.jellyfin.sdk.model.api.ItemSortBy
import org.jellyfin.sdk.model.api.SortOrder
import org.jellyfin.sdk.model.api.UserItemDataDto
import org.junit.Assert
import org.junit.Test
import kotlin.reflect.KClass

class TestHomeRowSamples {
    companion object {
        val SAMPLES =
            listOf(
                HomeRowConfig.RecentlyAdded(
                    parentId = UUID.randomUUID(),
                    viewOptions =
                        HomeRowViewOptions(
                            heightDp = 100,
                            spacing = 8,
                            contentScale = PrefContentScale.CROP,
                            aspectRatio = AspectRatio.FOUR_THREE,
                            imageType = ViewOptionImageType.THUMB,
                            showTitles = false,
                            useSeries = false,
                        ),
                ),
                HomeRowConfig.RecentlyReleased(
                    parentId = UUID.randomUUID(),
                    viewOptions = HomeRowViewOptions(),
                ),
                HomeRowConfig.Genres(
                    parentId = UUID.randomUUID(),
                    viewOptions = HomeRowViewOptions(),
                ),
                HomeRowConfig.Studios(parentId = UUID.randomUUID()),
                HomeRowConfig.ContinueWatching(
                    viewOptions = HomeRowViewOptions(),
                ),
                HomeRowConfig.NextUp(
                    viewOptions = HomeRowViewOptions(),
                ),
                HomeRowConfig.ContinueWatchingCombined(
                    viewOptions = HomeRowViewOptions(),
                ),
                HomeRowConfig.ByParent(
                    parentId = UUID.randomUUID(),
                    recursive = true,
                    sort = SortAndDirection(ItemSortBy.CRITIC_RATING, SortOrder.ASCENDING),
                    viewOptions = HomeRowViewOptions(),
                ),
                HomeRowConfig.GetItems(
                    title = "Episodes by date created",
                    filter =
                        HomeGetItemsFilter(
                            parentId = UUID.randomUUID(),
                            recursive = true,
                            isFavorite = true,
                            includeItemTypes = listOf(BaseItemKind.EPISODE),
                            sortBy = listOf(ItemSortBy.DATE_CREATED),
                            sortOrder = listOf(SortOrder.DESCENDING),
                        ),
                    viewOptions = HomeRowViewOptions(),
                ),
                HomeRowConfig.Favorite(kind = BaseItemKind.SERIES),
                HomeRowConfig.Recordings(),
                HomeRowConfig.TvPrograms(),
                HomeRowConfig.TvChannels(),
                HomeRowConfig.Suggestions(parentId = UUID.randomUUID()),
                HomeRowConfig.CustomEndpoint(
                    endpoint = "/path/to/items",
                    title = "Items",
                    query = listOf(KeyValueEntry("key", "value")),
                    headers = listOf(KeyValueEntry("X-Header", "1234")),
                ),
            )
    }

    @Test
    fun `Home row scales default to crop and preserve explicit choices`() {
        val defaults = Json.decodeFromString<HomeRowViewOptions>("{}")
        Assert.assertEquals(PrefContentScale.CROP, defaults.contentScale)
        Assert.assertEquals(PrefContentScale.CROP, defaults.episodeContentScale)

        val selected = HomeRowViewOptions(contentScale = PrefContentScale.FILL, episodeContentScale = PrefContentScale.FIT)
        Assert.assertEquals(selected, Json.decodeFromString<HomeRowViewOptions>(Json.encodeToString(selected)))
    }

    @Test
    fun `Home cards move episode details below posters and retain unwatched counts`() {
        val episode =
            BaseItem(
                BaseItemDto(
                    id = UUID.randomUUID(),
                    type = BaseItemKind.EPISODE,
                    seriesName = "Show",
                    name = "Episode title",
                    parentIndexNumber = 4,
                    indexNumber = 8,
                ),
            )
        Assert.assertEquals(HomeCardLabels("Show", "Episode title", "S4 E8"), homeCardLabels(episode))
        Assert.assertNull(homeCardCornerText(episode))
        val withEpisodeTitle = BaseItem(episode.data.copy(name = "Show", episodeTitle = "Alternate title"))
        Assert.assertEquals(HomeCardLabels("Show", "Alternate title", "S4 E8"), homeCardLabels(withEpisodeTitle))

        val season =
            BaseItem(
                BaseItemDto(
                    id = UUID.randomUUID(),
                    type = BaseItemKind.SEASON,
                    seriesName = "Show",
                    name = "Season 1",
                    userData =
                        UserItemDataDto(
                            playbackPositionTicks = 0L,
                            playCount = 0,
                            isFavorite = false,
                            lastPlayedDate = null,
                            played = false,
                            key = "",
                            itemId = UUID.randomUUID(),
                            unplayedItemCount = 7,
                        ),
                ),
            )
        Assert.assertEquals(HomeCardLabels("Show", "Season 1", null), homeCardLabels(season))
        Assert.assertEquals("7", homeCardCornerText(season))
    }

    @Test
    fun `Home cards handle missing episode metadata and allow hiding titles`() {
        val episode =
            BaseItem(
                BaseItemDto(
                    id = UUID.randomUUID(),
                    type = BaseItemKind.EPISODE,
                    name = "Episode title",
                    indexNumber = 3,
                ),
            )
        Assert.assertEquals(HomeCardLabels("Episode title", null, "E3"), homeCardLabels(episode))
        Assert.assertTrue(Json.decodeFromString<HomeRowViewOptions>("{}").showTitles)
        Assert.assertFalse(Json.decodeFromString<HomeRowViewOptions>("""{"showTitles":false}""").showTitles)
    }

    @Test
    fun `Check all types have a sample`() {
        // This ensures there is a sample for each possible HomeRowConfig type
        val foundTypes = mutableSetOf<KClass<out HomeRowConfig>>()
        SAMPLES.forEach {
            when (it) {
                is HomeRowConfig.ContinueWatching -> foundTypes.add(it::class)
                is HomeRowConfig.ContinueWatchingCombined -> foundTypes.add(it::class)
                is HomeRowConfig.Genres -> foundTypes.add(it::class)
                is HomeRowConfig.NextUp -> foundTypes.add(it::class)
                is HomeRowConfig.RecentlyAdded -> foundTypes.add(it::class)
                is HomeRowConfig.RecentlyReleased -> foundTypes.add(it::class)
                is HomeRowConfig.ByParent -> foundTypes.add(it::class)
                is HomeRowConfig.GetItems -> foundTypes.add(it::class)
                is HomeRowConfig.Favorite -> foundTypes.add(it::class)
                is HomeRowConfig.Recordings -> foundTypes.add(it::class)
                is HomeRowConfig.TvPrograms -> foundTypes.add(it::class)
                is HomeRowConfig.Suggestions -> foundTypes.add(it::class)
                is HomeRowConfig.TvChannels -> foundTypes.add(it::class)
                is HomeRowConfig.Studios -> foundTypes.add(it::class)
                is HomeRowConfig.CustomEndpoint -> foundTypes.add(it::class)
            }
        }
        Assert.assertEquals(HomeRowConfig::class.sealedSubclasses.size, foundTypes.size)
    }

    @Test
    fun `Print sample JSON`() {
        // This just prints out the JSON of the samples so developers can review
        val json =
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                prettyPrint = true
            }
        val string = json.encodeToString(SAMPLES)
        println(string)
        json.decodeFromString<List<HomeRowConfig>>(string)
    }

    @Test
    fun `Parse list of rows with an unknown type`() {
        val service =
            HomeSettingsService(
                context = mockk(),
                api = mockk(),
                serverRepository = mockk(),
                navDrawerService = mockk(),
                displayPreferencesService = mockk(),
                serverPluginApi = mockk(),
                serverDao = mockk(),
            )

        val str = """{
            "type": "HomePageSettings",
            "version": 1,
            "rows": [
                {
                    "type": "RecentlyAdded",
                    "parentId": "1dd1c2fd-2e1b-48e4-ba94-17a2350fe9cf"
                },
                {
                    "type": "Does not exist",
                    "viewOptions": {}
                }
            ]
        }"""

        val jsonElement = HomeSettingsService.jsonParser.parseToJsonElement(str)
        val settings = service.decode(jsonElement)
        Assert.assertEquals(1, settings.rows.size)
    }
}
