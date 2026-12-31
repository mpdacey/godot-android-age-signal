extends Node2D

func _on_Button_pressed():
	GodotAndroidAgeSignal.request_test_age_signals(_on_age_request_responded)

func _on_age_request_responded(status: String, lower_bound: int, upper_bound: int):
    print(str("Code: ", status, " | Lower Age Bound: ", lower_bound, " | Upper Age Bound: ", upper_bound))