extends Node

signal age_request_responded(status: String, lower_bound: int, upper_bound: int)
signal print_info(info: String)

const MAX_TEST_CASES = 8

var _age_signal_plugin_singleton : Object

func _init() -> void:
	if not Engine.has_singleton("GodotAndroidAgeSignal"):
		printerr("Couldn't find GodotAndroidAgeSignal singleton")
		return

	if not OS.get_name() == "Android":
		return

	_age_signal_plugin_singleton = Engine.get_singleton("GodotAndroidAgeSignal")
	print("GodotAndroidAgeSignal plugin initialized successfully.")
	_connect_signals()

func request_age_signal(listener: Callable = Callable()) -> void:
	if not _has_singleton():
		return

	if listener.is_valid():
		age_request_responded.connect(listener, CONNECT_ONE_SHOT)
	_age_signal_plugin_singleton.requestAgeSignal()

func request_test_age_signals(listener: Callable = Callable(), case_index: int = 0) -> void:
	if not _has_singleton():
		return
	
	if case_index >= MAX_TEST_CASES:
		return
	
	if listener.is_valid():
		age_request_responded.connect(listener, CONNECT_ONE_SHOT)
	
	age_request_responded.connect(request_test_age_signals.bind(listener, case_index+1).unbind(3), CONNECT_ONE_SHOT)
	print("Pinging for test case: ", case_index)
	_age_signal_plugin_singleton.requestTestAgeSignal(case_index)

func _connect_signals() -> void:
	if not _has_singleton():
		return

	_age_signal_plugin_singleton.connect("ageRequestResponded", age_request_responded.emit)
	_age_signal_plugin_singleton.connect("printInfo", print_info.emit)

func _has_singleton() -> bool:
	if _age_signal_plugin_singleton:
		return true
	else:
		printerr("GodotAndroidAgeSignal singleton hasn't been created")
		return false
