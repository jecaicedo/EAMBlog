package com.eam.blog

import android.app.Application
import com.eam.blog.data.local.AppDatabase

class EAMBlogApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
