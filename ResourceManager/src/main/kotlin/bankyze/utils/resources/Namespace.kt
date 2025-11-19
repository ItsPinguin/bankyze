package bankyze.utils.resources

import java.util.concurrent.ConcurrentHashMap

class Namespace(val namespaceName: String) : Cleanable {
  private val registryMap: MutableMap<String, Registry<*>> = ConcurrentHashMap()

  fun <T : Resource> createRegistry(registryName: String): Registry<T> {
    if (registryMap.containsKey(registryName)) {
      throw IllegalArgumentException("Registry '$registryName' already exists!")
    }
    registryMap[registryName] = Registry<T>(registryName)
    @Suppress("UNCHECKED_CAST")
    return registryMap[registryName]!! as Registry<T>
  }

  operator fun <T : Resource> get(registryName: String): Registry<T>? {
    @Suppress("UNCHECKED_CAST")
    return registryMap[registryName] as Registry<T>?
  }

  override fun toString(): String {
    return "Namespace(namespaceName='$namespaceName', registryMap=$registryMap)"
  }

  override fun clean() {
    registryMap.forEach { it.value.clean() }
    registryMap.clear()
  }
}