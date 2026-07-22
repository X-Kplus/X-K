package com.xk.passwordstrength.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

/**
 * Base viewmodel providing the viewModelScope for coroutine launching.
 * Concrete view models use Hilt to inject their own dependencies.
 */
abstract class BaseViewModel : ViewModel() {
    protected val scope get() = viewModelScope
}
