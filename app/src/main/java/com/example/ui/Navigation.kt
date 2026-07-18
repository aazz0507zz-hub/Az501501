package com.example.ui

sealed class Screen(val route: String, val titleAr: String, val titleEn: String) {
    object Login : Screen("login", "تسجيل الدخول", "Login")
    object Dashboard : Screen("dashboard", "مركز القيادة", "Dashboard")
    object Hotspots : Screen("hotspots", "البؤر الحرارية", "Hotspots")
    object HotspotDetail : Screen("hotspot/{id}", "تحليل البؤرة الحرارية", "Hotspot Detail") {
        fun createRoute(id: String) = "hotspot/$id"
    }
    object Vulnerability : Screen("vulnerability", "مؤشر الهشاشة", "Vulnerability")
    object DataQuality : Screen("data_quality", "جودة البيانات", "Data Quality")
    object Sensors : Screen("sensors", "إدارة الحساسات والأصول", "Sensors")
    object InvestmentOptimizer : Screen("investment_optimizer", "محسن الاستثمار والمياه", "Investment Optimizer")
    object InterventionsSimulator : Screen("interventions_simulator", "محاكي التدخلات والموافقات", "Interventions Simulator")
    object Projects : Screen("projects", "المشاريع والعمليات", "Projects")
    object ProjectDetail : Screen("project/{id}", "تفاصيل المشروع والتدقيق", "Project Detail") {
        fun createRoute(id: String) = "project/$id"
    }
    object Operations : Screen("operations", "لوحة مسار العمليات", "Operations (Kanban)")
    object Field : Screen("field", "الوضع الميداني والمزامنة", "Field Mode (Mobile)")
    object Impact : Screen("impact", "مؤشر قياس الأثر والفعالية", "Impact Measurement")
    object ClimateMemory : Screen("climate_memory", "الذاكرة المناخية المعرفية", "Climate Memory")
    object Canopy : Screen("canopy", "الغطاء الشجري والأشجار", "Canopy & Trees")
    object TreeDetail : Screen("tree/{id}", "الملف الرقمي للشجرة", "Digital Tree Profile") {
        fun createRoute(id: String) = "tree/$id"
    }
    object Shade : Screen("shade", "ذكاء الظل والمحاكاة الزمنية", "Shade Intelligence")
    object HeatEvent : Screen("heat_event", "إدارة موجات الحر الحرجة", "Heat Wave Event")
    object Copilot : Screen("copilot", "مساعد حائل المناخي الذكي", "Climate Copilot AI")
    object AdminUsers : Screen("admin_users", "التحكم في الحسابات", "User Administration")
    object AdminRequests : Screen("admin_requests", "مراجعة طلبات الدخول", "Membership Requests")
    object AdminAudit : Screen("admin_audit", "سجل التدقيق والأمن السيبراني", "Security Audit Trails")
}
