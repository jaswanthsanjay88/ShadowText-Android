package org.briarproject.shadowtext.headless

import dagger.Component
import org.briarproject.bramble.BrambleCoreEagerSingletons
import org.briarproject.bramble.BrambleCoreModule
import org.briarproject.bramble.BrambleJavaEagerSingletons
import org.briarproject.bramble.BrambleJavaModule
import org.briarproject.shadowtext.ShadowTextCoreEagerSingletons
import org.briarproject.shadowtext.ShadowTextCoreModule
import java.security.SecureRandom
import javax.inject.Singleton

@Component(
    modules = [
        BrambleCoreModule::class,
        BrambleJavaModule::class,
        ShadowTextCoreModule::class,
        HeadlessModule::class
    ]
)
@Singleton
internal interface ShadowTextHeadlessApp : BrambleCoreEagerSingletons, ShadowTextCoreEagerSingletons,
    BrambleJavaEagerSingletons, HeadlessEagerSingletons {

    fun getRouter(): Router

    fun getSecureRandom(): SecureRandom
}
