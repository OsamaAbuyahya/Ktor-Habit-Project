package os.abuyahya.habit.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf

enum class Language(val code: String) {
    EN("en"),
    AR("ar");

    companion object {
        fun fromCode(code: String?): Language? = entries.firstOrNull { it.code == code }
    }
}

/**
 * All user-facing text, in English and Arabic. Texts come from the Hayya prototype.
 *
 * Kept in Kotlin (not Compose resources) so the language can switch instantly inside the app,
 * as the Welcome screen's language button needs.
 */
data class Strings(
    val appName: String,
    val otherLanguage: String,
    val back: String,
    val tryAgain: String,

    // Welcome
    val tagline: String,
    val welcomeBody: String,
    val demoGroup: String,
    val demoStatus: String,
    val signUp: String,
    val logIn: String,

    // Sign up
    val signUpTitle: String,
    val signUpSubtitle: String,
    val name: String,
    val email: String,
    val password: String,
    val passwordHelper: String,
    val createAccount: String,
    val creatingAccount: String,
    val haveAccount: String,
    val logInInstead: String,
    val passwordWeak: String,
    val passwordOkay: String,
    val passwordStrong: String,
    val showPassword: String,
    val hidePassword: String,

    // Log in
    val logInTitle: String,
    val logInSubtitle: String,
    val forgotPassword: String,
    val loggingIn: String,
    val noAccount: String,
    val forgotPasswordSoon: String,

    // Errors
    val errorNameRequired: String,
    val errorNameTooLong: String,
    val errorEmailInvalid: String,
    val errorEmailTaken: String,
    val errorPasswordWeak: String,
    val errorPasswordWrong: String,
    val errorPasswordRequired: String,
    val offlineTitle: String,
    val offlineBody: String,
    val errorGeneric: String,

    // Today (placeholder until M2)
    val today: String,
    val hello: (name: String) -> String,
    val emptyTitle: String,
    val emptyBody: String,
    val createFirstHabit: String,
    val habitsComingSoon: String,
    val logOut: String,
)

val EnglishStrings = Strings(
    appName = "Hayya",
    otherLanguage = "العربية",
    back = "Back",
    tryAgain = "Try again",
    tagline = "Daily habits, done together.",
    welcomeBody = "Pick a habit, check in each day, and see which friends showed up today.",
    demoGroup = "Morning Crew",
    demoStatus = "4 of 5 checked in today",
    signUp = "Sign up",
    logIn = "Log in",
    signUpTitle = "Create your account",
    signUpSubtitle = "Takes less than a minute.",
    name = "Name",
    email = "Email",
    password = "Password",
    passwordHelper = "At least 8 characters, including a number",
    createAccount = "Create account",
    creatingAccount = "Creating account…",
    haveAccount = "Already have an account?",
    logInInstead = "Log in instead",
    passwordWeak = "Weak",
    passwordOkay = "Okay",
    passwordStrong = "Strong",
    showPassword = "Show password",
    hidePassword = "Hide password",
    logInTitle = "Welcome back",
    logInSubtitle = "Your friends are checking in.",
    forgotPassword = "Forgot password?",
    loggingIn = "Logging in…",
    noAccount = "New here?",
    forgotPasswordSoon = "Password reset is coming soon",
    errorNameRequired = "Tell us what to call you.",
    errorNameTooLong = "Keep it to 50 characters or less.",
    errorEmailInvalid = "That email doesn’t look right.",
    errorEmailTaken = "This email already has an account.",
    errorPasswordWeak = "Too easy to guess. Use 8+ characters with a number.",
    errorPasswordWrong = "That password doesn’t match. Try again or reset it.",
    errorPasswordRequired = "Enter your password.",
    offlineTitle = "You’re offline",
    offlineBody = "Check your connection and try again.",
    errorGeneric = "Something went wrong. Try again in a moment.",
    today = "Today",
    hello = { name -> "Hi, $name" },
    emptyTitle = "No habits yet",
    emptyBody = "Start with one small thing you want to do every day.",
    createFirstHabit = "Create your first habit",
    habitsComingSoon = "Creating habits is coming in the next update",
    logOut = "Log out",
)

val ArabicStrings = Strings(
    appName = "هيّا",
    otherLanguage = "English",
    back = "رجوع",
    tryAgain = "حاول مجددًا",
    tagline = "عاداتك اليومية، مع أصدقائك.",
    welcomeBody = "اختر عادة، وسجّل كل يوم، وشاهد من سجّل من أصدقائك اليوم.",
    demoGroup = "شلة الصباح",
    demoStatus = "سجّل 4 من 5 اليوم",
    signUp = "إنشاء حساب",
    logIn = "تسجيل الدخول",
    signUpTitle = "أنشئ حسابك",
    signUpSubtitle = "لن يستغرق أكثر من دقيقة.",
    name = "الاسم",
    email = "البريد الإلكتروني",
    password = "كلمة المرور",
    passwordHelper = "8 أحرف على الأقل، منها رقم واحد",
    createAccount = "إنشاء الحساب",
    creatingAccount = "جارٍ إنشاء الحساب…",
    haveAccount = "لديك حساب بالفعل؟",
    logInInstead = "سجّل الدخول بدلاً من ذلك",
    passwordWeak = "ضعيفة",
    passwordOkay = "مقبولة",
    passwordStrong = "قوية",
    showPassword = "إظهار كلمة المرور",
    hidePassword = "إخفاء كلمة المرور",
    logInTitle = "أهلاً بعودتك",
    logInSubtitle = "أصدقاؤك يسجّلون الآن.",
    forgotPassword = "نسيت كلمة المرور؟",
    loggingIn = "جارٍ تسجيل الدخول…",
    noAccount = "جديد هنا؟",
    forgotPasswordSoon = "استعادة كلمة المرور قريبًا",
    errorNameRequired = "أخبرنا باسمك.",
    errorNameTooLong = "الحد الأقصى 50 حرفًا.",
    errorEmailInvalid = "يبدو أن البريد الإلكتروني غير صحيح.",
    errorEmailTaken = "هذا البريد مسجّل لدينا بالفعل.",
    errorPasswordWeak = "كلمة المرور سهلة التخمين. استخدم 8 أحرف أو أكثر مع رقم.",
    errorPasswordWrong = "كلمة المرور غير صحيحة. حاول مجددًا أو أعد تعيينها.",
    errorPasswordRequired = "أدخل كلمة المرور.",
    offlineTitle = "لا يوجد اتصال بالإنترنت",
    offlineBody = "تحقق من اتصالك وحاول مجددًا.",
    errorGeneric = "حدث خطأ ما. حاول مجددًا بعد قليل.",
    today = "اليوم",
    hello = { name -> "أهلاً، $name" },
    emptyTitle = "لا توجد عادات بعد",
    emptyBody = "ابدأ بشيء صغير تريد فعله كل يوم.",
    createFirstHabit = "أنشئ عادتك الأولى",
    habitsComingSoon = "إنشاء العادات قادم في التحديث القادم",
    logOut = "تسجيل الخروج",
)

fun stringsFor(language: Language): Strings = when (language) {
    Language.EN -> EnglishStrings
    Language.AR -> ArabicStrings
}

val LocalStrings = staticCompositionLocalOf { EnglishStrings }
