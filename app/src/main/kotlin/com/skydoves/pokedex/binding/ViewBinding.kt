/*
 * Designed and developed by 2022 skydoves (Jaewoong Eum)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.skydoves.pokedex.binding

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.databinding.BindingAdapter
import androidx.palette.graphics.Palette
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.google.android.material.card.MaterialCardView
import com.skydoves.androidribbon.RibbonRecyclerView
import com.skydoves.androidribbon.ribbonView
import com.skydoves.pokedex.R
import com.skydoves.pokedex.core.model.PokemonInfo
import com.skydoves.pokedex.utils.PokemonTypeUtils
import com.skydoves.pokedex.utils.SpacesItemDecoration
import com.skydoves.progressview.ProgressView
import com.skydoves.whatif.whatIfNotNullOrEmpty

object ViewBinding {

  @JvmStatic
  @BindingAdapter("toast")
  fun bindToast(view: View, text: String?) {
    text.whatIfNotNullOrEmpty {
      Toast.makeText(view.context, it, Toast.LENGTH_SHORT).show()
    }
  }

  @JvmStatic
  @BindingAdapter("paletteImage", "paletteCard")
  fun bindLoadImagePalette(view: AppCompatImageView, url: String, paletteCard: MaterialCardView) {
    Glide.with(view.context)
      .load(url)
      .listener(
        object : RequestListener<Drawable> {
          override fun onLoadFailed(
            e: GlideException?,
            model: Any?,
            target: Target<Drawable>,
            isFirstResource: Boolean,
          ): Boolean {
            return false
          }

          override fun onResourceReady(
            resource: Drawable,
            model: Any,
            target: Target<Drawable>?,
            dataSource: DataSource,
            isFirstResource: Boolean,
          ): Boolean {
            val drawable = resource as BitmapDrawable
            val bitmap = drawable.bitmap
            Palette.Builder(bitmap).generate {
              it?.let { palette ->
                val rgb = palette.dominantSwatch?.rgb
                if (rgb != null) {
                  paletteCard.setCardBackgroundColor(rgb)
                }
              }
            }
            return false
          }
        },
      ).into(view)
  }

  @JvmStatic
  @BindingAdapter("paletteImage", "paletteView")
  fun bindLoadImagePaletteView(view: AppCompatImageView, url: String, paletteView: View) {
    val context = view.context
    Glide.with(context)
      .load(url)
      .listener(
        object : RequestListener<Drawable> {
          override fun onLoadFailed(
            e: GlideException?,
            model: Any?,
            target: Target<Drawable>,
            isFirstResource: Boolean,
          ): Boolean {
            return false
          }

          override fun onResourceReady(
            resource: Drawable,
            model: Any,
            target: Target<Drawable>?,
            dataSource: DataSource,
            isFirstResource: Boolean,
          ): Boolean {
            val drawable = resource as BitmapDrawable
            val bitmap = drawable.bitmap
            Palette.Builder(bitmap).generate { palette ->
              val light = palette?.lightVibrantSwatch?.rgb
              val domain = palette?.dominantSwatch?.rgb
              if (domain != null) {
                if (light != null) {
                  val gradientDrawable = GradientDrawable(
                    GradientDrawable.Orientation.BOTTOM_TOP,
                    intArrayOf(light, domain),
                  )
                  paletteView.background = gradientDrawable
                } else {
                  paletteView.setBackgroundColor(domain)
                }
                if (context is AppCompatActivity) {
                  context.window.apply {
                    addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
                    statusBarColor = domain
                  }
                }
              }
            }
            return false
          }
        },
      ).into(view)
  }

  @JvmStatic
  @BindingAdapter("collectorArtwork", "collectorFrame")
  fun bindCollectorArtwork(view: AppCompatImageView, url: String?, frame: View) {
    // Reset recycled card frames before Glide returns the next entry's image.
    frame.setBackgroundResource(R.drawable.collector_artwork)
    Glide.with(view)
      .load(url)
      .fitCenter()
      .disallowHardwareConfig()
      .listener(
        object : RequestListener<Drawable> {
          override fun onLoadFailed(
            e: GlideException?,
            model: Any?,
            target: Target<Drawable>,
            isFirstResource: Boolean,
          ): Boolean = false

          override fun onResourceReady(
            resource: Drawable,
            model: Any,
            target: Target<Drawable>?,
            dataSource: DataSource,
            isFirstResource: Boolean,
          ): Boolean {
            val bitmap = (resource as? BitmapDrawable)?.bitmap ?: return false
            val dark = ContextCompat.getColor(frame.context, R.color.collector_artwork_dark)
            // Use a small sampling area and keep the gradient behind the artwork.
            val palette = Palette.from(bitmap).resizeBitmapArea(4096).generate()
            val accent = palette.getVibrantColor(palette.getDominantColor(dark))
            val density = frame.resources.displayMetrics.density
            frame.background = GradientDrawable(
              GradientDrawable.Orientation.TL_BR,
              intArrayOf(ColorUtils.blendARGB(accent, dark, 0.42f), dark),
            ).apply {
              cornerRadius = 7f * density
              setStroke(
                density.toInt().coerceAtLeast(1),
                ContextCompat.getColor(frame.context, R.color.collector_border),
              )
            }
            return false
          }
        },
      ).into(view)
  }

  @JvmStatic
  @BindingAdapter("gone")
  fun bindGone(view: View, shouldBeGone: Boolean) {
    view.visibility = if (shouldBeGone) {
      View.GONE
    } else {
      View.VISIBLE
    }
  }

  @JvmStatic
  @BindingAdapter("onBackPressed")
  fun bindOnBackPressed(view: View, onBackPress: Boolean) {
    val context = view.context
    if (onBackPress && context is OnBackPressedDispatcherOwner) {
      view.setOnClickListener {
        context.onBackPressedDispatcher.onBackPressed()
      }
    }
  }

  @JvmStatic
  @BindingAdapter("bindPokemonTypes")
  fun bindPokemonTypes(recyclerView: RibbonRecyclerView, types: List<PokemonInfo.TypeResponse>?) {
    types.whatIfNotNullOrEmpty {
      recyclerView.clear()
      if (recyclerView.itemDecorationCount == 0) {
        recyclerView.addItemDecoration(SpacesItemDecoration())
      }
      for (type in it) {
        with(recyclerView) {
          addRibbon(
            ribbonView(context) {
              setText(type.type.name)
              setTextColor(Color.WHITE)
              setPaddingLeft(32f)
              setPaddingRight(32f)
              setPaddingTop(2f)
              setPaddingBottom(10f)
              setTextSize(16f)
              setRibbonRadius(120f)
              setTextStyle(Typeface.BOLD)
              setRibbonBackgroundColorResource(
                PokemonTypeUtils.getTypeColor(type.type.name),
              )
            }.apply {
              maxLines = 1
              gravity = Gravity.CENTER
            },
          )
        }
      }
    }
  }

  @JvmStatic
  @BindingAdapter("progressView_labelText")
  fun bindProgressViewLabelText(progressView: ProgressView, text: String?) {
    progressView.labelText = text
  }

  @JvmStatic
  @BindingAdapter("progressView_progress")
  fun bindProgressViewProgress(progressView: ProgressView, value: Int?) {
    if (value != null) {
      progressView.progress = value.toFloat()
    }
  }

  @JvmStatic
  @BindingAdapter("progressView_max")
  fun bindProgressViewMax(progressView: ProgressView, value: Int?) {
    if (value != null) {
      progressView.max = value.toFloat()
    }
  }
}
