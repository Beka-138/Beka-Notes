import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

/**
 * Shortcut to the `libs` version catalog in Gradle Kotlin DSL scripts.
 *
 * Keeps convention plugins concise when resolving dependencies from the shared catalog.
 */
val Project.bekalibs
    get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

/**
 * Возвращает обязательное публичное свойство сборки из `gradle.properties`.
 *
 * Используется конвеншн-плагинами для версий SDK и приложения
 * (`MIN_SDK`, `TARGET_SDK`, `VERSION_CODE`, `VERSION_NAME`).
 *
 * @throws IllegalArgumentException если ключ не задан в `gradle.properties`.
 */
fun Project.buildProperty(key: String): String =
    requireNotNull(providers.gradleProperty(key).orNull?.trim()) {
        "Свойство '$key' отсутствует в gradle.properties"
    }

/** То же, что [buildProperty], но приводит значение к [Int] (уровни SDK и versionCode). */
fun Project.buildPropertyInt(key: String): Int = buildProperty(key).toInt()
