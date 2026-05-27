package pl.edu.pl.demo;

public class AppInfo {
    private String autor;
    private String framework;
    private String wersja;

    public AppInfo(String autor, String framework, String wersja) {
        this.autor = autor;
        this.framework = framework;
        this.wersja = wersja;
    }

    public String getAutor() { return autor; }
    public String getFramework() { return framework; }
    public String getWersja() { return wersja; }
}
