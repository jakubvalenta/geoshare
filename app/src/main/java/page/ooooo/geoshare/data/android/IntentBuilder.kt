package page.ooooo.geoshare.data.android

import android.content.Intent

data class IntentBuilderComponent(val packageName: String, val className: String)

interface IntentBuilder {
    var action: String?
    val component: IntentBuilderComponent?
    var `package`: String?
    var type: String?

    fun addCategory(category: String)
    fun getDoubleExtra(name: String, defaultValue: Double): Double
    fun putExtra(name: String, value: Double)
    fun setClassName(packageName: String, className: String)

    fun build(): Intent
}

class DefaultIntentBuilder : IntentBuilder {
    private val intent = Intent()

    override var action: String?
        get() = intent.action
        set(value) {
            intent.action = value
        }

    override val component: IntentBuilderComponent?
        get() = intent.component?.run { IntentBuilderComponent(packageName, className) }

    override var `package`: String?
        get() = intent.`package`
        set(value) {
            intent.`package` = value
        }

    override var type: String?
        get() = intent.type
        set(value) {
            intent.type = value
        }

    override fun addCategory(category: String) {
        intent.addCategory(category)
    }

    override fun getDoubleExtra(name: String, defaultValue: Double) =
        intent.getDoubleExtra(name, defaultValue)

    override fun putExtra(name: String, value: Double) {
        intent.putExtra(name, value)
    }

    override fun setClassName(packageName: String, className: String) {
        intent.setClassName(packageName, className)
    }

    override fun build() = intent
}

class FakeIntentBuilder : IntentBuilder {
    private val categories: MutableList<String> = mutableListOf()
    private val doubleExtras: MutableMap<String, Double> = mutableMapOf()

    override var action: String? = null
    override var component: IntentBuilderComponent? = null
        private set
    override var `package`: String? = null
    override var type: String? = null

    override fun addCategory(category: String) {
        categories.add(category)
    }

    override fun getDoubleExtra(name: String, defaultValue: Double) =
        doubleExtras.getOrDefault(name, defaultValue)

    override fun putExtra(name: String, value: Double) {
        doubleExtras[name] = value
    }

    override fun setClassName(packageName: String, className: String) {
        component = IntentBuilderComponent(packageName, className)
    }

    override fun build(): Intent {
        throw NotImplementedError()
    }
}
