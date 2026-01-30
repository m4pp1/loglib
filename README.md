mappy's possibly reusable logging library

setup
* see build.gradle for how to add as a submodule etc

calls
* note that internally it uses 'context.getCacheDir()' for log file location, so it should write straight into your application directory (eg. Device File Explorer -> /data/data/com.YOUR.APP/log.txt) 
* add an "FLogger.Init(context);" call at some reasonable entry point 
* call "FLogger.Log(TAG, ...)" you'd normally "Log.d(TAG, ...)" 

activity
* launch LogViewActivity
