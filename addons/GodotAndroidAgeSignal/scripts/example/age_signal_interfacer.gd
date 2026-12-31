extends Node
class_name AgeSignalInterfacer

#TODO: Uncomment when plugin is enabled
#func _ready() -> void:
#	if OS.is_debug_build():
#		GodotAndroidAgeSignal.request_test_age_signals(_print_info)
#		GodotAndroidAgeSignal.print_info.connect(print)
#	else:
#		GodotAndroidAgeSignal.request_age_signal()

func _print_info(status: String, lower_bound: int, upper_bound: int) -> void:
	print(str("Status: ", status, " | Lower bound: ", lower_bound, " | Upper bound: ", upper_bound))
