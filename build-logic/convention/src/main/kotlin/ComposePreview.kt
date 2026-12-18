import com.android.build.api.dsl.CommonExtension
import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.HasHostTestsBuilder
import com.android.build.api.variant.HostTestBuilder
import com.android.build.api.variant.VariantBuilder

/** AGP берёт ресурсы для Compose Preview из UnitTest каждого варианта, включая Release. */
fun <D, V> AndroidComponentsExtension<D, V, *>.configureComposePreview()
    where D : CommonExtension, V : VariantBuilder, V : HasHostTestsBuilder {
    beforeVariants { variant ->
        variant.hostTests.getValue(HostTestBuilder.UNIT_TEST_TYPE).apply {
            enable = true
            includeAndroidResources = true
        }
    }
    finalizeDsl { android ->
        // Без тестов в модуле Gradle принимает сгенерированный R.jar за тестовые классы.
        // Оставляем его в classpath, исключая только из поиска тестов.
        android.testOptions.unitTests.all { it.exclude("**/*.jar") }
    }
}
