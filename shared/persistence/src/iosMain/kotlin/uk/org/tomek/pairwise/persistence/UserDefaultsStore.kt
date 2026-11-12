package uk.org.tomek.pairwise.persistence

import platform.Foundation.NSUserDefaults

/**
 * [KeyValueStore] backed by [NSUserDefaults].
 *
 * iOS owns flushing the plist, so there is nothing to synchronise after a write.
 */
class UserDefaultsStore : KeyValueStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }
}
