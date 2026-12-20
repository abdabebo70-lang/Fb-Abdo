// ============================================================
// رسالة التحديث: "صلي علي محمد" (تظهر مرة واحدة يومياً فقط)
// ============================================================
private void showUpdateDialogIfNeeded() {

    // جلب تاريخ اليوم الحالي بصيغة yyyy-MM-dd
    java.text.SimpleDateFormat sdf =
            new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
    String today = sdf.format(new java.util.Date());

    // جلب آخر تاريخ ظهرت فيه الرسالة
    String lastShownDate = prefs.getString("last_update_date", "");

    // لو ظهرت النهاردة بالفعل، لا تعرضها تاني
    if (today.equals(lastShownDate)) {
        return;
    }

    // حفظ تاريخ اليوم عشان متظهرش تاني نفس اليوم
    prefs.edit()
            .putString("last_update_date", today)
            .apply();

    new AlertDialog.Builder(this)
            .setTitle("صلي علي محمد")
            .setMessage(UPDATE_MESSAGE)
            .setCancelable(false)
            .setPositiveButton("حسناً، شكراً 👍", null)
            .show();
}
