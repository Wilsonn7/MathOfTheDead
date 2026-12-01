package com.example.mobiletechnologysolution.graphics

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.collision.BoundingBox
import net.mgsx.gltf.loaders.glb.GLBLoader
import net.mgsx.gltf.loaders.gltf.GLTFLoader

/**
 * Safe, cached GLTF / GLB 3D Model Loader with automatic bounding box normalization,
 * Diffuse/Ambient material attribute setup, and custom furniture color overrides.
 */
object ModelLoaderSafe {

    private val modelCache = mutableMapOf<String, Model>()
    private val boundingBoxCache = mutableMapOf<String, BoundingBox>()

    var lastLoadError: String = ""
        private set

    fun loadModel(internalPath: String): Model? {
        val path = internalPath.trim().replace('\\', '/')
        if (modelCache.containsKey(path)) {
            return modelCache[path]
        }

        try {
            val fileHandle = Gdx.files.internal(path)
            if (!fileHandle.exists()) {
                lastLoadError = "File not found: $path"
                Gdx.app?.log("ModelLoaderSafe", lastLoadError)
                return null
            }

            val asset = if (path.endsWith(".glb", ignoreCase = true)) {
                GLBLoader().load(fileHandle)
            } else if (path.endsWith(".gltf", ignoreCase = true)) {
                GLTFLoader().load(fileHandle)
            } else {
                null
            }

            if (asset != null) {
                val scene = asset.scene
                val model = scene.model
                val modelName = internalPath.substringAfterLast('/').lowercase()

                // Ensure GLB materials have standard libGDX Diffuse texture & bright Ambient color attributes
                for (mat in model.materials) {
                    if (!mat.has(TextureAttribute.Diffuse)) {
                        for (attr in mat) {
                            if (attr is TextureAttribute) {
                                mat.set(TextureAttribute.createDiffuse(attr.textureDescription.texture))
                                break
                            }
                        }
                    }

                    val matName = mat.id.lowercase()

                    // Apply custom furniture colors for Level 2 Hospital models
                    if (modelName.contains("bed") || modelName.contains("cabinetbed")) {
                        if (matName.contains("frame") || matName.contains("post") || matName.contains("metal") || matName.contains("leg")) {
                            // Bed frame / metal posts: Sleek Black
                            mat.set(ColorAttribute.createDiffuse(Color(0.08f, 0.08f, 0.08f, 1.0f)))
                            mat.set(ColorAttribute.createAmbient(Color(0.2f, 0.2f, 0.2f, 1.0f)))
                        } else {
                            // Mattress & blanket: Clean White
                            mat.set(ColorAttribute.createDiffuse(Color(0.95f, 0.95f, 0.95f, 1.0f)))
                            mat.set(ColorAttribute.createAmbient(Color(0.9f, 0.9f, 0.9f, 1.0f)))
                        }
                    } else if (modelName.contains("desk") || modelName.contains("chair") || modelName.contains("bench") || modelName.contains("table")) {
                        // Desks, chairs, and benches: Rich Wood Brown
                        mat.set(ColorAttribute.createDiffuse(Color(0.55f, 0.35f, 0.20f, 1.0f)))
                        mat.set(ColorAttribute.createAmbient(Color(0.6f, 0.4f, 0.25f, 1.0f)))
                    } else {
                        if (!mat.has(ColorAttribute.Diffuse)) {
                            mat.set(ColorAttribute.createDiffuse(Color.WHITE))
                        }
                        mat.set(ColorAttribute.createAmbient(Color(1.0f, 1.0f, 1.0f, 1.0f)))
                    }
                }

                modelCache[path] = model

                val bounds = BoundingBox()
                scene.model.calculateBoundingBox(bounds)
                boundingBoxCache[path] = bounds

                val dim = Vector3()
                bounds.getDimensions(dim)
                lastLoadError = ""
                Gdx.app?.log("ModelLoaderSafe", "Successfully loaded GLTF/GLB model: $path (Dimensions: $dim)")
                return model
            } else {
                lastLoadError = "GLBLoader returned null for $path"
                return null
            }
        } catch (e: Throwable) {
            val errMsg = "${e.javaClass.simpleName}: ${e.localizedMessage ?: e.toString()}"
            lastLoadError = errMsg
            Gdx.app?.error("ModelLoaderSafe", "Failed to load GLTF/GLB asset at $path: $errMsg", e)
            return null
        }
    }

    fun loadModelInstanceNormalized(
        internalPath: String,
        targetHeightMeters: Float = 2.0f,
        outBounds: BoundingBox? = null
    ): ModelInstance? {
        val model = loadModel(internalPath) ?: return null
        val bounds = boundingBoxCache[internalPath] ?: BoundingBox().also { model.calculateBoundingBox(it) }

        if (outBounds != null) {
            outBounds.set(bounds)
        }

        val instance = ModelInstance(model)
        val dim = Vector3()
        bounds.getDimensions(dim)
        val currentHeight = dim.y.coerceAtLeast(0.01f)
        val scaleFactor = targetHeightMeters / currentHeight

        instance.transform.idt()
        instance.transform.scl(scaleFactor)

        return instance
    }

    fun getBoundingBox(internalPath: String): BoundingBox? {
        return boundingBoxCache[internalPath]
    }

    fun clearCache() {
        for ((path, model) in modelCache) {
            try {
                model.dispose()
            } catch (e: Throwable) {
                Gdx.app?.error("ModelLoaderSafe", "Error disposing Model: $path", e)
            }
        }
        modelCache.clear()
        boundingBoxCache.clear()
        lastLoadError = ""
        Gdx.app?.log("ModelLoaderSafe", "ModelLoaderSafe cache cleared completely.")
    }
}
