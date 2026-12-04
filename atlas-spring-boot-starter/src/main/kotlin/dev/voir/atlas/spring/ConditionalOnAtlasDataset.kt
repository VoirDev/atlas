package dev.voir.atlas.spring

import org.springframework.boot.context.properties.bind.Bindable
import org.springframework.boot.context.properties.bind.Binder
import org.springframework.context.annotation.Condition
import org.springframework.context.annotation.ConditionContext
import org.springframework.context.annotation.Conditional
import org.springframework.core.type.AnnotatedTypeMetadata

/**
 * Applies a configuration only when the `atlas.*` properties install a dataset.
 * @property name Dataset name, as `atlas.datasets` lists it, or `states` or `cities`.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@Conditional(OnAtlasDatasetCondition::class)
internal annotation class ConditionalOnAtlasDataset(val name: String)

/** Tests [ConditionalOnAtlasDataset] against the environment. */
internal class OnAtlasDatasetCondition : Condition {
    /**
     * @param context Supplies the environment.
     * @param metadata The annotated configuration.
     * @return True when the named dataset is configured.
     */
    override fun matches(context: ConditionContext, metadata: AnnotatedTypeMetadata): Boolean {
        val name = metadata.getAnnotationAttributes(ConditionalOnAtlasDataset::class.java.name)
            ?.get("name") as? String ?: return false
        val binder = Binder.get(context.environment)
        val strings = Bindable.listOf(String::class.java)

        return when (name) {
            AtlasDatasets.STATES, AtlasDatasets.CITIES ->
                binder.bind("atlas.$name.countries", strings).orElse(null).orEmpty().isNotEmpty()
            else -> name in AtlasDatasets.listed(binder.bind("atlas.datasets", strings).orElse(null).orEmpty())
        }
    }
}
