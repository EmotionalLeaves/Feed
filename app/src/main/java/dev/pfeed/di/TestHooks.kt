package dev.pfeed.di

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * What the on-device smoke test reaches into. An entry point costs nothing at runtime and keeps
 * test-only fields out of [dev.pfeed.MainActivity].
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface TestHooks {
    val mediaHealth: dev.pfeed.data.repo.MediaHealth
    val sourceChecker: dev.pfeed.source.SourceChecker
    val sourceRegistry: dev.pfeed.source.SourceRegistry
    val tubeAdapter: dev.pfeed.source.tube.TubeAdapter
    val httpJson: dev.pfeed.source.net.HttpJson
    val searchRepository: dev.pfeed.data.repo.SearchRepository
    val library: dev.pfeed.data.repo.LibraryRepository
    val offlineStore: dev.pfeed.data.repo.OfflineStore
    val settingsExporter: dev.pfeed.data.repo.SettingsExporter
    val feedSessions: dev.pfeed.data.repo.FeedSessionFactory
    val clipMaker: dev.pfeed.player.ClipMaker
    val catalog: dev.pfeed.data.catalog.CatalogRepository
}
