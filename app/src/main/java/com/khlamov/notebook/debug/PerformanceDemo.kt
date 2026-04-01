package com.khlamov.notebook.debug

import android.app.Activity
import android.content.Context
import org.slf4j.LoggerFactory
import java.lang.ref.WeakReference

object PerformanceDemo {

    private val log = LoggerFactory.getLogger(PerformanceDemo::class.java)

    // ==========================================
    // ПРОБЛЕМА 1: Тяжёлая работа в Main Thread
    // ==========================================

    /**
     * ПРОБЛЕМНЫЙ КОД: тяжёлые вычисления блокируют UI.
     * Пользователь видит зависание интерфейса (ANR при >5 сек).
     */
    fun heavyWorkOnMainThread() {
        log.warn("SLOW: Запуск тяжёлых вычислений в Main Thread...")
        val start = System.currentTimeMillis()

        // Симуляция тяжёлой работы
        var result = 0L
        for (i in 0 until 50_000_000) {
            result += i * i
        }

        val elapsed = System.currentTimeMillis() - start
        log.warn("SLOW: Вычисления заняли {} мс в Main Thread, result={}", elapsed, result)
    }

    /**
     * ИСПРАВЛЕНИЕ: выполнять в фоновом потоке.
     * UI остаётся отзывчивым.
     */
    fun heavyWorkInBackground(onComplete: (Long) -> Unit) {
        log.info("FIXED: Запуск тяжёлых вычислений в фоновом потоке...")

        Thread {
            val start = System.currentTimeMillis()
            var result = 0L
            for (i in 0 until 50_000_000) {
                result += i * i
            }
            val elapsed = System.currentTimeMillis() - start
            log.info("FIXED: Вычисления заняли {} мс в фоновом потоке", elapsed)
            onComplete(elapsed)
        }.start()
    }

    // ==========================================
    // ПРОБЛЕМА 2: Неэффективная работа с коллекциями
    // ==========================================

    /**
     * ПРОБЛЕМНЫЙ КОД: создание огромного количества объектов,
     * повторные аллокации и копирования списков.
     * Создаёт давление на GC, вызывает частые паузы.
     */
    fun inefficientCollections(): Int {
        log.warn("SLOW: Неэффективная работа с коллекциями...")
        val start = System.currentTimeMillis()

        // Каждый раз создаётся новый список при добавлении
        var list = listOf<String>()
        for (i in 0 until 100_000) {
            list = list + "item_$i" // O(n) на каждое добавление
        }

        val elapsed = System.currentTimeMillis() - start
        log.warn("SLOW: {} элементов за {} мс (копирование списка)", list.size, elapsed)
        return list.size
    }

    /**
     * ИСПРАВЛЕНИЕ: использовать MutableList, добавлять напрямую.
     * O(1) амортизированное время на добавление.
     */
    fun efficientCollections(): Int {
        log.info("FIXED: Эффективная работа с коллекциями...")
        val start = System.currentTimeMillis()

        val list = mutableListOf<String>()
        for (i in 0 until 100_000) {
            list.add("item_$i") // O(1) амортизированное
        }

        val elapsed = System.currentTimeMillis() - start
        log.info("FIXED: {} элементов за {} мс (mutableList)", list.size, elapsed)
        return list.size
    }

    // ==========================================
    // ПРОБЛЕМА 3: Утечка через Context
    // ==========================================

    private var leakedContext: Context? = null

    /**
     * ПРОБЛЕМНЫЙ КОД: хранение Activity Context в синглтоне.
     * При пересоздании Activity старый Context утекает.
     */
    fun leakContext(context: Context) {
        leakedContext = context
        log.error("LEAK: Context сохранён в синглтоне — потенциальная утечка!")
    }

    /**
     * ИСПРАВЛЕНИЕ: использовать Application Context.
     * Application живёт всё время работы приложения, утечки нет.
     */
    fun safeContext(context: Context) {
        leakedContext = context.applicationContext
        log.info("FIXED: Используется Application Context")
    }
}
