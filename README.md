# Godot Android Age Signals
This repository was made in response to the incoming new child safety laws for some states in the USA.
This plugin made for Godot 4.x was designed to interface with the Google Age Signals API so that developers can be compliant with these laws in their Godot games.

# How to install
In the releases, you will find the latest plugin release. Download and unzip it and put the addons folder in the root directory of your Godot game project.
Next, open Project -> Project Settings, and under the plugins tab, enable the GodotAndroidAgeSignal plugin.

# How to use Godot Android Age Signals
The plugin will automatically enable an autoload script that will initialize and connect to the Google servers when the game is launched.
This script has two public facing functions that you can use.

request_age_signal(listener: Callable) : This script will ping the Age Signal API to get the age range of the user if applicable. Only submit a listener if you are required to use the age information for segments of your game. DO NOT STORE THIS RETURNED DATA.

request_test_age_signals(listener: Callable) : This script will ping the Fake Age Signal API to get a series of hardcoded test conditions to see if the plugin is working correctly. Attach a listener to view the output of the Fake Age Signal API responses.

I've included an example age signals interfacer script to use for very basic needs in scripts/example. The code will need to be uncommented when the plugin is enabled. Add this age signals interfacer to the main scene so that it will run when first launched.
