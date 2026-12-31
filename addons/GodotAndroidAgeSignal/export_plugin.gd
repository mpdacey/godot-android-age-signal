@tool
extends EditorPlugin

const PLUGIN_AUTOLOAD := &"GodotAndroidAgeSignal"
const PLUGIN_AUTOLOAD_PATH := "res://addons/GodotAndroidAgeSignal/scripts/age_signal_interfacer.gd"

# A class member to hold the editor export plugin during its lifecycle.
var export_plugin : AndroidExportPlugin

func _enter_tree() -> void:
	_add_plugin()

func _exit_tree() -> void:
	_remove_plugin()

func _add_plugin() -> void:
    	export_plugin = AndroidExportPlugin.new()
    	add_export_plugin(export_plugin)

func _remove_plugin() -> void:
    remove_export_plugin(export_plugin)
    export_plugin = null

func _add_autoloads() -> void:
    add_autoload_singleton(PLUGIN_AUTOLOAD, PLUGIN_AUTOLOAD_PATH)

func _remove_autoloads() -> void:
    remove_autoload_singleton(PLUGIN_AUTOLOAD)

class AndroidExportPlugin extends EditorExportPlugin:
	var _plugin_name = "GodotAndroidAgeSignal"

	func _supports_platform(platform) -> void:
		if platform is EditorExportPlatformAndroid:
			return true
		return false

	func _get_android_libraries(platform, debug) -> void:
		if debug:
			return PackedStringArray([_plugin_name + "/bin/debug/" + _plugin_name + "-debug.aar"])
		else:
			return PackedStringArray([_plugin_name + "/bin/release/" + _plugin_name + "-release.aar"])

	func _get_android_dependencies(platform, debug) -> void:
		if debug:
			return PackedStringArray(
			    [
			        "com.google.android.play:age-signals:0.0.6"
			    ]
			)
		else:
			return PackedStringArray(
                [
                    "com.google.android.play:age-signals:0.0.6"
                ]
            )

	func _get_name() -> void:
		return _plugin_name
