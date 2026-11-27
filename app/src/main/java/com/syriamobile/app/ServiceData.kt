package com.syriamobile.app

/**
 * عدّل أو أضف أو احذف أي عنصر هنا بسهولة لتحديث القوائم.
 * بعض الأكواد قد تتغير من وقت لآخر حسب الشركة، تأكد منها دوريًا.
 */

enum class ActionType { USSD, SMS }

data class ServiceItem(
    val title: String,       // اسم الخدمة
    val subtitle: String,    // وصف قصير
    val type: ActionType,
    val ussdCode: String? = null,     // مثال: "*100#"
    val smsNumber: String? = null,    // مثال: "1445"
    val smsBody: String? = null       // مثال: "م"
) {
    val displayCode: String
        get() = when (type) {
            ActionType.USSD -> ussdCode ?: ""
            ActionType.SMS -> "إرسال \"$smsBody\" إلى $smsNumber"
        }
}

data class ServiceCategory(
    val company: String,   // "سيريتل" أو "MTN"
    val categoryName: String,
    val items: List<ServiceItem>
)

object ServiceRepository {

    fun getAllCategories(): List<ServiceCategory> = listOf(

        // ---------------- سيريتل: الرصيد والشحن ----------------
        ServiceCategory(
            "سيريتل", "الرصيد والشحن", listOf(
                ServiceItem("معرفة الرصيد", "استعلام عن رصيدك الحالي", ActionType.USSD, ussdCode = "*100#"),
                ServiceItem("أسعار فئات الشحن", "استعلام عن أسعار الشحن قبل وبعد الضريبة", ActionType.USSD, ussdCode = "*199#"),
                ServiceItem("خدمات الرصيد", "قائمة بجميع خدمات الرصيد", ActionType.USSD, ussdCode = "*222#"),
                ServiceItem("سعر الدقيقة والرسالة", "استعلام عن التعرفة الحالية", ActionType.USSD, ussdCode = "*155#"),
                ServiceItem("كفيها عالحساب", "خدمة تأجيل الدفع عند نفاد الرصيد", ActionType.USSD, ussdCode = "*188#"),
                ServiceItem("إهداء رصيد", "تحويل رصيد لخط آخر", ActionType.USSD, ussdCode = "*1233#"),
                ServiceItem("برنامج شكراً (النقاط)", "استبدال نقاط المكافآت", ActionType.USSD, ussdCode = "*1111#")
            )
        ),

        // ---------------- سيريتل: الباقات ----------------
        ServiceCategory(
            "سيريتل", "الباقات", listOf(
                ServiceItem("باقات سيرف الشهرية", "تصفح وتفعيل باقات الإنترنت والدقائق", ActionType.USSD, ussdCode = "*999#"),
                ServiceItem("تفعيل باقات سيرف (رسائل)", "تفعيل الباقات عبر قائمة الرسائل", ActionType.USSD, ussdCode = "*113#"),
                ServiceItem("باقات التجوال", "باقات بيانات التجوال خارج سوريا", ActionType.USSD, ussdCode = "*151#"),
                ServiceItem("باقات التواصل الاجتماعي والساعات", "باقات مخصصة لتطبيقات التواصل", ActionType.USSD, ussdCode = "*606#"),
                ServiceItem("باقات الإنترنت الليلية و Extreme", "باقات إنترنت لوقت الليل", ActionType.USSD, ussdCode = "*070#"),
                ServiceItem("باقات ياهلا شباب", "باقات مخصصة للشباب", ActionType.USSD, ussdCode = "*080#"),
                ServiceItem("باقة صبايا", "تفعيل أو إلغاء باقة صبايا", ActionType.USSD, ussdCode = "*666#"),
                ServiceItem("خدمة سنة الصلاحية", "تمديد صلاحية الخط", ActionType.USSD, ussdCode = "*128#")
            )
        ),

        // ---------------- سيريتل: خدمات عامة ----------------
        ServiceCategory(
            "سيريتل", "خدمات عامة", listOf(
                ServiceItem("خدمات مسبق الدفع (شاملة)", "القائمة الرئيسية لجميع الخدمات", ActionType.USSD, ussdCode = "*111#"),
                ServiceItem("تطبيق أقرب إليك", "رابط تحميل تطبيقات سيريتل", ActionType.USSD, ussdCode = "*580#"),
                ServiceItem("تحويل الخط لسوبر سيرف", "تغيير باقة الخط الأساسية", ActionType.USSD, ussdCode = "*055#"),
                ServiceItem("التحكم بالأرقام المسجلة باسمك", "إدارة الخطوط المسجلة باسمك", ActionType.USSD, ussdCode = "*159#"),
                ServiceItem("خدمة رقمي الجديد", "إدارة رقم الهاتف", ActionType.USSD, ussdCode = "*171#"),
                ServiceItem("التصريح عن فقدان الجوال", "الإبلاغ عن جهاز مفقود أو مسروق", ActionType.USSD, ussdCode = "*134#"),
                ServiceItem("خدمة الجوجوك", "ألعاب وخدمات ترفيهية", ActionType.USSD, ussdCode = "*633#"),
                ServiceItem("خدمة يانصيب", "المشاركة في يانصيب سيريتل", ActionType.USSD, ussdCode = "*144#")
            )
        ),

        // ---------------- سيريتل: سيريتل كاش ----------------
        ServiceCategory(
            "سيريتل", "سيريتل كاش", listOf(
                ServiceItem("فتح/استخدام سيريتل كاش", "الدخول إلى خدمات المحفظة الإلكترونية", ActionType.USSD, ussdCode = "*3040#"),
                ServiceItem("حركة حساب تاجر (كاش)", "استعلام حساب التاجر في سيريتل كاش", ActionType.USSD, ussdCode = "*4030#")
            )
        ),

        // ---------------- سيريتل: الأمان والحظر ----------------
        ServiceCategory(
            "سيريتل", "الأمان والحظر", listOf(
                ServiceItem("حظر المكالمات الدولية", "منع كل المكالمات الدولية الصادرة", ActionType.USSD, ussdCode = "*331#"),
                ServiceItem("حظر الدولية ما عدا بلد محدد", "السماح ببلد واحد وحظر الباقي", ActionType.USSD, ussdCode = "*332#"),
                ServiceItem("حظر الدولية والمحلية", "حظر شامل للمكالمات الدولية والمحلية", ActionType.USSD, ussdCode = "*333#")
            )
        ),

        // ---------------- MTN: خدمات عامة ----------------
        ServiceCategory(
            "MTN", "خدمات عامة", listOf(
                ServiceItem("خدمات شاملة", "القائمة الرئيسية لجميع خدمات MTN", ActionType.USSD, ussdCode = "*111#")
            )
        ),

        // ---------------- MTN: الباقات ----------------
        ServiceCategory(
            "MTN", "الباقات", listOf(
                ServiceItem("باقات الساعات", "باقات إنترنت لعدد ساعات محدد", ActionType.USSD, ussdCode = "*228#"),
                ServiceItem("باقات السهر", "باقات إنترنت لوقت الليل", ActionType.USSD, ussdCode = "*012#"),
                ServiceItem("باقات وخدمات إنترنت سبيد", "باقات إنترنت سريعة", ActionType.USSD, ussdCode = "*234#"),
                ServiceItem("باقات يلا", "باقات مكالمات وإنترنت مجمّعة", ActionType.USSD, ussdCode = "*444#")
            )
        ),

        // ---------------- MTN: الدفع الإلكتروني ----------------
        ServiceCategory(
            "MTN", "MTN كاش", listOf(
                ServiceItem("فتح/استخدام MTN كاش", "الدخول إلى خدمات المحفظة الإلكترونية", ActionType.USSD, ussdCode = "*2021#")
            )
        ),

        // ---------------- مثال على خدمة عبر رسالة SMS ----------------
        ServiceCategory(
            "عام", "خدمات عبر الرسائل (مثال قابل للتعديل)", listOf(
                ServiceItem(
                    "مثال: تفعيل خدمة عبر SMS",
                    "عدّل الرقم والنص في ServiceData.kt ليطابق الخدمة الفعلية",
                    ActionType.SMS,
                    smsNumber = "1445",
                    smsBody = "م"
                )
            )
        )
    )
}
