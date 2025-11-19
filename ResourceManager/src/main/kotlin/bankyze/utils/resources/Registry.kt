package bankyze.utils.resources

import java.util.concurrent.ConcurrentHashMap

class Registry<T : Resource> (/*val type: Class<T>, */val registryName: String) : Cleanable {
  private val resourceMap: MutableMap<String, ResourceHandle<T>> = ConcurrentHashMap()
  var lazyRegistry : Boolean = false

  fun registerResource(resourceName: String, resource: T?) : ResourceHandle<T>? {
    if (resource as? T == null /*|| !type.isInstance(resource) && resource != null*/) {
      throw IllegalArgumentException("Resource '$resourceName' is not of type ${/*type.name*/0} but of type ${resource?.javaClass?.name}!")
      return null
    }
    if (resourceMap.containsKey(resourceName)) {
      resourceMap[resourceName]?.resource = resource as?T
    } else {
      resourceMap[resourceName] = ResourceHandle(resource as? T, this, resourceName)
    }
    return resourceMap[resourceName]
  }

  @Deprecated("Use getHandle() instead")
  fun getResource(resourceName: String): T? {
    return resourceMap[resourceName]?.resource
  }

  @Deprecated("Use getHandle() instead")
  operator fun get(resourceName: String): T? {
    return resourceMap[resourceName]?.resource
  }

  fun getHandle(resourceName: String) : ResourceHandle<T>? {
    return resourceMap[resourceName]?.pickup()
  }

  fun notifyUnused(handle: ResourceHandle<T>) {
    if (!lazyRegistry) return
    resourceMap.remove(handle.resourceName)
  }

  override fun toString(): String {
    return "Registry(registryName='$registryName', resourceMap=$resourceMap)"
  }

  override fun clean() {

    resourceMap.clear()
  }
}