package bankyze.utils.resources

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import com.google.gson.annotations.JsonAdapter
import java.lang.reflect.Type

@JsonAdapter(WrappedResource.Adapter::class)
class WrappedResource<T : Resource>(
  private var value : T? = null,
  @Transient
  private var handle: ResourceHandle<T>? = null ) {
  @Transient
  private var namespace: String = ""
  @Transient
  private var registry: String = ""
  @Transient
  private var resource: String = ""

  private var path : String? = null

  fun get() : T? {
    return handle?.resource ?: value
  }

  /**
   * Using this will not change the handle value but release it and set the actual value.
   * If you which to modify the handle, use setPath() instead.
   * Or if you want to change the handle value, get its resource location and use it.
   */
  fun set(value: T?) {
    handle?.release()
    handle = null
    this.value = value
  }

  fun setPath(namespace: String, registry: String, resource: String) : WrappedResource<T> {
    this.namespace = namespace
    this.registry = registry
    this.resource = resource
    this.path = "$namespace:$registry/$resource"
    handle?.release()
    handle = ResourceManager.getHandle<T>(namespace, registry, resource)
    return this
  }

  fun setPath(path: String) : WrappedResource<T> {
    val path = ResourceManager.parseResourcePath(path)
    setPath(path[0], path[1], path[2])
    return this
  }

  override fun toString(): String {
    return value.toString()
  }

  class Adapter : JsonDeserializer<WrappedResource<*>>, JsonSerializer<WrappedResource<*>> {
    override fun deserialize(
      p0: JsonElement?,
      p1: Type?,
      p2: JsonDeserializationContext?
    ): WrappedResource<*>? {
      return p0?.asString?.let { WrappedResource<Resource>().setPath(it) }
    }

    override fun serialize(
      p0: WrappedResource<*>?,
      p1: Type?,
      p2: JsonSerializationContext?
    ): JsonElement? {
      return p2?.serialize(p0?.path)
    }
  }
}