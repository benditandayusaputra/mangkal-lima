package id.mangkal.jobs;

public enum MessageTemplate {
    MORNING_PLAN("mangkal_jadwal_pagi"),
    MOVE_REMINDER("mangkal_pengingat_pindah"),
    PLAN_CHANGED("mangkal_jadwal_berubah"),
    LOGIN_LINK("mangkal_tautan_masuk");

    private final String whatsappName;

    MessageTemplate(String whatsappName) {
        this.whatsappName = whatsappName;
    }

    public String whatsappName() {
        return whatsappName;
    }
}
