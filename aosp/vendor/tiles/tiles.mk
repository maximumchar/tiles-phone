# TilesOS vendor overlay makefile (included by device/product mk when building AOSP)
# Patch 0001 will install Selawik font files system-wide & replace Roboto fallback order.

PRODUCT_COPY_FILES += \
    vendor/tiles/fonts/selawk.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Selawik-Regular.ttf \
    vendor/tiles/fonts/selawkb.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Selawik-Bold.ttf \
    vendor/tiles/fonts/selawkl.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Selawik-Light.ttf \
    vendor/tiles/fonts/selawksl.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Selawik-Semilight.ttf \
    vendor/tiles/fonts/selawksb.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Selawik-Semibold.ttf

# Future patch hooks:
# - PRODUCT_PACKAGES += TilesLauncher (Patch 0006)
# - PRODUCT_PACKAGES += TilesIME      (Patch 0008)
# - PRODUCT_PROPERTY_OVERRIDES += ro.tiles.version=0.1-alpha
