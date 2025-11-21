package bankyze.utils.resources

import java.util.concurrent.atomic.AtomicInteger

class ResourceHandle<T : Resource> (
  val parentRegistry: Registry<T>? = null,
  val resourceName: String? = null
) {
  var resource: T? = null
  var usageCount = AtomicInteger(0)
  var isPinned = false

  constructor(resource: T? = null, parentRegistry: Registry<T>? = null, resourceName: String) : this(parentRegistry, resourceName) {
    this.resource = resource
  }

  fun acquire() : ResourceHandle<T> {
    usageCount.incrementAndGet()
    return this
  }

  fun release() {
    usageCount.decrementAndGet()
    if (usageCount.get() == 0 && !isPinned) {
      parentRegistry?.notifyUnused(this)
    }
  }

  override fun toString(): String {
    return "ResourceHandle(resourceName=$resourceName, resource=$resource, usageCount=$usageCount, isPinned=$isPinned)"
  }


}