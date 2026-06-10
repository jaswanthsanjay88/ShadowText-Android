package org.briarproject.shadowtext.headless

import dagger.Component
import org.briarproject.bramble.BrambleCoreEagerSingletons
import org.briarproject.bramble.BrambleCoreModule
import org.briarproject.bramble.BrambleJavaEagerSingletons
import org.briarproject.bramble.BrambleJavaModule
import org.briarproject.bramble.api.crypto.CryptoComponent
import org.briarproject.shadowtext.ShadowTextCoreEagerSingletons
import org.briarproject.shadowtext.ShadowTextCoreModule
import org.briarproject.shadowtext.api.test.TestDataCreator
import javax.inject.Singleton

@Component(
    modules = [
        BrambleCoreModule::class,
        BrambleJavaModule::class,
        ShadowTextCoreModule::class,
        HeadlessTestModule::class
    ]
)
@Singleton
internal interface ShadowTextHeadlessTestApp : BrambleCoreEagerSingletons, ShadowTextCoreEagerSingletons,
    BrambleJavaEagerSingletons, HeadlessEagerSingletons {

    fun getRouter(): Router

    fun getCryptoComponent(): CryptoComponent

    fun getTestDataCreator(): TestDataCreator
}
