package com.khatirdaricafe.pos.data

import com.khatirdaricafe.pos.data.dao.MenuItemDao
import com.khatirdaricafe.pos.data.entity.MenuItemEntity

object MenuSeeder {
    suspend fun seedIfEmpty(dao: MenuItemDao) {
        if (dao.getCount() == 0) {
            dao.insertAll(getAllMenuItems())
        } else if (dao.getCategoryCount("ADD ON") == 0) {
            dao.insertAll(getAddOnItems())
        }
    }

    private fun getAddOnItems(): List<MenuItemEntity> = listOf(
        m("ADD ON", "Water bisleri", 20),
        m("ADD ON", "Water kingfisher", 30),
        m("ADD ON", "Glass", 10),
        mv("ADD ON", "Coldrink", "Small", 20),
        mv("ADD ON", "Coldrink", "Large", 50),
        m("ADD ON", "Soda", 30),
        m("ADD ON", "Redbull", 120),
        m("ADD ON", "Campa", 30)
    )

    private fun getAllMenuItems(): List<MenuItemEntity> {
        val items = mutableListOf<MenuItemEntity>()

        // ── VEG STARTER ──
        val vs = "VEG STARTER"
        items += m(vs, "Dahi Ke Sholey (5pcs)", 300)
        items += m(vs, "Spring Roll (veg)", 250)
        items += m(vs, "Paneer Tikka", 290)
        items += m(vs, "Masala Soya Chaap", 250)
        items += m(vs, "Malai Soya Chaap", 250)
        items += m(vs, "Mashroom Tikka", 270)
        items += m(vs, "Paneer Pakora", 220)
        items += m(vs, "Mix Pakora", 200)
        items += m(vs, "Peanut Masala", 180)
        items += m(vs, "Masala Papad", 120)
        items += m(vs, "Chilli Potato", 200)
        items += m(vs, "Honey Chilli Potato", 220)
        items += m(vs, "Veg Manchurian (Gravy)", 280)
        items += m(vs, "Veg Manchurian (Dry)", 320)
        items += m(vs, "Chilli Paneer (Gravy)", 250)
        items += m(vs, "Chilli Paneer (Dry)", 300)
        items += m(vs, "Veg Mix Maggie", 120)
        items += m(vs, "French Fries", 150)
        items += m(vs, "Peri Peri French Fries", 180)
        items += m(vs, "Cheese French Fries", 220)
        items += m(vs, "Crispy Corn", 250)
        items += m(vs, "Corn Chaat", 250)
        items += m(vs, "Peri Peri Corn", 220)

        // ── ROLL ──
        val roll = "ROLL"
        items += m(roll, "Veg Roll", 130)
        items += m(roll, "Egg Roll", 160, isVeg = false)
        items += m(roll, "Paneer Roll", 160)
        items += m(roll, "Chicken Tikka Roll", 190, isVeg = false)
        items += m(roll, "Chicken Afghani Roll", 200, isVeg = false)
        items += m(roll, "Special Chicken Roll", 220, isVeg = false)

        // ── PASTA ──
        val pasta = "PASTA"
        items += m(pasta, "White Sauce Pasta", 250)
        items += m(pasta, "Red Sauce Pasta", 250)
        items += m(pasta, "Mix Sauce Pasta", 280)

        // ── FRIED RICE ──
        val fr = "FRIED RICE"
        items += mv(fr, "Veg. Fried Rice", "Half", 150)
        items += mv(fr, "Veg. Fried Rice", "Full", 200)
        items += mv(fr, "Egg Fried Rice", "Half", 150, isVeg = false)
        items += mv(fr, "Egg Fried Rice", "Full", 240, isVeg = false)
        items += mv(fr, "Paneer Fried Rice", "Half", 170)
        items += mv(fr, "Paneer Fried Rice", "Full", 220)
        items += mv(fr, "Chicken Fried Rice", "Half", 190, isVeg = false)
        items += mv(fr, "Chicken Fried Rice", "Full", 250, isVeg = false)

        // ── MOMOS (8 Pcs) ──
        val momos = "MOMOS"
        for ((type, vp, pp, cp) in listOf(
            Q("Steam Momos (8Pcs.)", 110, 130, 150),
            Q("Fried Momos (8Pcs.)", 130, 150, 170),
            Q("Tandoori Momos (8Pcs.)", 130, 150, 170),
            Q("Kurkure Momos (8Pcs.)", 140, 160, 180),
            Q("Chilly Momos (8Pcs.)", 140, 160, 180),
            Q("Creamy Momos (8Pcs.)", 150, 170, 190)
        )) {
            items += mv(momos, type, "Veg", vp)
            items += mv(momos, type, "Paneer", pp)
            items += mv(momos, type, "Chicken", cp, isVeg = false)
        }

        // ── NON-VEG STARTER ──
        val nvs = "NON-VEG STARTER"
        items += m(nvs, "Chilly Chicken (Special)", 410, isVeg = false)
        items += m(nvs, "Chicken Seekh Kawab", 280, isVeg = false)
        items += m(nvs, "Mutton Seekh Kawab", 300, isVeg = false)
        items += mv(nvs, "Tandoori Chicken", "Half", 250, isVeg = false)
        items += mv(nvs, "Tandoori Chicken", "Full", 490, isVeg = false)
        items += mv(nvs, "Afgani Chiken", "Half", 270, isVeg = false)
        items += mv(nvs, "Afgani Chiken", "Full", 530, isVeg = false)
        items += mv(nvs, "Crispy Fried Chicken", "Half", 270, isVeg = false)
        items += mv(nvs, "Crispy Fried Chicken", "Full", 530, isVeg = false)
        items += m(nvs, "Chicken Tikka (Boneless)", 320, isVeg = false)
        items += m(nvs, "Chicken Malai Tikka", 350, isVeg = false)

        // ── NOODLES ──
        val noodles = "NOODLES"
        items += mv(noodles, "Veg. Noodles", "Half", 150)
        items += mv(noodles, "Veg. Noodles", "Full", 180)
        items += mv(noodles, "Chilli Garlic Nodles", "Half", 150)
        items += mv(noodles, "Chilli Garlic Nodles", "Full", 200)
        items += mv(noodles, "Hakka Noodles", "Half", 150)
        items += mv(noodles, "Hakka Noodles", "Full", 200)
        items += mv(noodles, "Paneer Noodles", "Half", 150)
        items += mv(noodles, "Paneer Noodles", "Full", 200)
        items += mv(noodles, "Egg Noodles", "Half", 150, isVeg = false)
        items += mv(noodles, "Egg Noodles", "Full", 200, isVeg = false)
        items += mv(noodles, "Veg. Schezwan Noodles", "Half", 150)
        items += mv(noodles, "Veg. Schezwan Noodles", "Full", 200)
        items += mv(noodles, "Chicken Noodles", "Half", 180, isVeg = false)
        items += mv(noodles, "Chicken Noodles", "Full", 240, isVeg = false)

        // ── VEG MAIN COURSE ──
        val vmc = "VEG MAIN COURSE"
        items += mv(vmc, "Paneer Butter Masala (Special)", "Half", 200)
        items += mv(vmc, "Paneer Butter Masala (Special)", "Full", 350)
        items += mv(vmc, "Paneer Tikka Masala", "Half", 200)
        items += mv(vmc, "Paneer Tikka Masala", "Full", 350)
        items += mv(vmc, "Shahi Paneer", "Half", 200)
        items += mv(vmc, "Shahi Paneer", "Full", 350)
        items += mv(vmc, "Kadhai Paneer", "Half", 200)
        items += mv(vmc, "Kadhai Paneer", "Full", 350)
        items += mv(vmc, "Matar Paneer", "Half", 200)
        items += mv(vmc, "Matar Paneer", "Full", 350)
        items += mv(vmc, "Paneer Lababdar", "Half", 200)
        items += mv(vmc, "Paneer Lababdar", "Full", 350)
        items += mv(vmc, "Matar Mashroom", "Half", 190)
        items += mv(vmc, "Matar Mashroom", "Full", 320)
        items += mv(vmc, "Soya Chaap Masala Curry", "Half", 200)
        items += mv(vmc, "Soya Chaap Masala Curry", "Full", 350)
        items += mv(vmc, "Dal Makhani (Special)", "Half", 200)
        items += mv(vmc, "Dal Makhani (Special)", "Full", 380)
        items += mv(vmc, "Dal Tadka", "Half", 190)
        items += mv(vmc, "Dal Tadka", "Full", 350)
        items += mv(vmc, "Mix Veg", "Half", 180)
        items += mv(vmc, "Mix Veg", "Full", 250)

        // ── BURGER ──
        val burger = "BURGER"
        items += m(burger, "Aloo Tikki Burger", 100)
        items += m(burger, "Veggie Burger", 120)
        items += m(burger, "Veggie Cheese Burger", 150)
        items += m(burger, "Chicken Burger", 180, isVeg = false)

        // ── NON-VEG MAIN COURSE ──
        val nvmc = "NON-VEG MAIN COURSE"
        items += mv(nvmc, "Butter Chicken (Special)", "Qtr", 200, isVeg = false)
        items += mv(nvmc, "Butter Chicken (Special)", "Half", 350, isVeg = false)
        items += mv(nvmc, "Butter Chicken (Special)", "Full", 580, isVeg = false)
        items += mv(nvmc, "Chicken Curry (Home Style)", "Qtr", 220, isVeg = false)
        items += mv(nvmc, "Chicken Curry (Home Style)", "Half", 370, isVeg = false)
        items += mv(nvmc, "Chicken Curry (Home Style)", "Full", 600, isVeg = false)
        items += mv(nvmc, "Tawa Chicken", "Qtr", 200, isVeg = false)
        items += mv(nvmc, "Tawa Chicken", "Half", 350, isVeg = false)
        items += mv(nvmc, "Tawa Chicken", "Full", 580, isVeg = false)
        items += mv(nvmc, "Chicken Masala", "Qtr", 200, isVeg = false)
        items += mv(nvmc, "Chicken Masala", "Half", 350, isVeg = false)
        items += mv(nvmc, "Chicken Masala", "Full", 580, isVeg = false)
        items += mv(nvmc, "Kadhai Chicken", "Qtr", 200, isVeg = false)
        items += mv(nvmc, "Kadhai Chicken", "Half", 350, isVeg = false)
        items += mv(nvmc, "Kadhai Chicken", "Full", 580, isVeg = false)
        items += mv(nvmc, "Chicken Rara", "Qtr", 210, isVeg = false)
        items += mv(nvmc, "Chicken Rara", "Half", 360, isVeg = false)
        items += mv(nvmc, "Chicken Rara", "Full", 590, isVeg = false)
        items += mv(nvmc, "Handi Chiken", "Qtr", 220, isVeg = false)
        items += mv(nvmc, "Handi Chiken", "Half", 380, isVeg = false)
        items += mv(nvmc, "Handi Chiken", "Full", 580, isVeg = false)
        items += mv(nvmc, "Mutton Curry (Home Style)", "Qtr", 260, isVeg = false)
        items += mv(nvmc, "Mutton Curry (Home Style)", "Half", 480, isVeg = false)
        items += mv(nvmc, "Mutton Curry (Home Style)", "Full", 800, isVeg = false)
        items += mv(nvmc, "Egg Curry", "2Pcs", 130, isVeg = false)
        items += mv(nvmc, "Egg Curry", "4Pcs", 190, isVeg = false)
        items += mv(nvmc, "Egg Curry", "6Pcs", 250, isVeg = false)
        items += mv(nvmc, "Egg Bhurji", "3Pcs.", 130, isVeg = false)
        items += mv(nvmc, "Egg Bhurji", "5Pcs.", 200, isVeg = false)

        // ── RICE ──
        val rice = "RICE"
        items += mv(rice, "Plain Rice", "Full", 100)
        items += mv(rice, "Jeera Rice", "Full", 140)
        items += mv(rice, "Veg Briyani", "Half", 120)
        items += mv(rice, "Veg Briyani", "Full", 200)
        items += mv(rice, "Chicken Briyani", "Half", 150, isVeg = false)
        items += mv(rice, "Chicken Briyani", "Full", 250, isVeg = false)

        // ── BREADS ──
        val breads = "BREADS"
        items += m(breads, "Tandoori Roti (Plain)", 10)
        items += m(breads, "Tandoori Roti (Butter)", 15)
        items += m(breads, "Naan (Plain)", 30)
        items += m(breads, "Naan (Butter)", 35)
        items += m(breads, "Garlic Butter Naan", 50)
        items += m(breads, "Laccha Paratha", 40)
        items += m(breads, "Missi Roti", 50)
        items += m(breads, "Aloo Pyaz Paratha", 100)
        items += m(breads, "Paneer Paratha", 120)
        items += m(breads, "Egg Paratha", 150, isVeg = false)

        // ── COLD BEVERAGES ──
        val cb = "COLD BEVERAGES"
        items += m(cb, "Cold Coffee", 100)
        items += m(cb, "Chocolate Cold Coffee", 120)
        items += m(cb, "Oreo/Kitkat/Chocolate Shake", 130)
        items += m(cb, "Strawberry/Pinapple Shake", 130)

        // ── BOWL COMBO ──
        val bc = "BOWL COMBO"
        items += m(bc, "Rice + Dal Makhni/Dal Tadka", 150)
        items += m(bc, "Manchurian+Fried Rice/Veg Noodle", 200)
        items += m(bc, "Chilly Paneer + Fried Rice/Noodle", 220)
        items += m(bc, "Chilly Chicken + Fried Rice/Noodle", 250, isVeg = false)

        // ── SOUP ──
        val soup = "SOUP"
        items += m(soup, "Veg Soup", 150)
        items += m(soup, "Chicken Soup", 200, isVeg = false)
        items += mv(soup, "Hot N Sour", "Veg", 150)
        items += mv(soup, "Hot N Sour", "Non Veg", 220, isVeg = false)
        items += mv(soup, "Manchow Soup", "Veg", 150)
        items += mv(soup, "Manchow Soup", "Non Veg", 220, isVeg = false)

        // ── THALI ──
        val thali = "THALI"
        items += m(thali, "Normal Veg Thali", 200)
        items += m(thali, "Deluxe Veg Thali", 270)
        items += m(thali, "Deluxe Non-Veg Thali", 300, isVeg = false)

        // ── SALAD & HOT BEVERAGES ──
        val sahb = "SALAD & HOT BEVERAGES"
        items += m(sahb, "Veg Mix Salad", 150)
        items += m(sahb, "Tea (Adrak/Elaichi/Masala)", 30)
        items += m(sahb, "Hot Coffee", 40)

        // ── ADD ON ──
        items += getAddOnItems()

        return items
    }

    private fun m(category: String, name: String, price: Int, isVeg: Boolean = true) =
        MenuItemEntity(name = name, category = category, price = price, isVeg = isVeg)

    private fun mv(category: String, name: String, variant: String, price: Int, isVeg: Boolean = true) =
        MenuItemEntity(name = name, category = category, variant = variant, price = price, isVeg = isVeg)

    private data class Q(val name: String, val vegPrice: Int, val paneerPrice: Int, val chickenPrice: Int)
}
