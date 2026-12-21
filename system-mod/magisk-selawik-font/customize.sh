#!/system/bin/sh
# Magisk / KernelSU customize script — sets clean permissions on system/fonts
set_perm_recursive "$MODPATH/system/fonts" 0 0 0755 0644
ui_print "- Installed Selawik system font (SIL OFL 1.1)"
ui_print "- Reboot to apply across all Android apps & SystemUI"
