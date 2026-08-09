# Lab06 – Spring Boot + Thymeleaf: Custom ViewResolver

วิชา CP353002 Principles of Software Design
ผู้จัดทำ: จิรภัทร สีสาร (673380574-5)

## เกี่ยวกับโปรเจกต์

โปรเจกต์นี้สาธิตการตั้งค่า **Custom ViewResolver** ใน Spring Boot + Thymeleaf โดยเปลี่ยนโฟลเดอร์เก็บ template จากค่า default (`templates/`) ให้ใช้โฟลเดอร์ที่กำหนดเองแทน ทำให้เห็นว่า ViewResolver ทำงานอย่างไร และสามารถปรับแต่งได้อย่างไรโดยไม่ต้องแก้โค้ดใน Controller

## สิ่งที่ใช้

- Java (Spring Boot)
- Spring Web (spring-boot-starter-web)
- Spring Thymeleaf (spring-boot-starter-thymeleaf)
- Maven
- IDE: VS Code (Windows + PowerShell)

## โครงสร้างโปรเจกต์

```
src/main/java/com/example/demo/
├── DemoApplication.java
├── config/
│   └── ThymeleafConfig.java     # กำหนด custom ViewResolver
└── controller/
    └── HomeController.java      # คืนค่า view "home" และ "about"

src/main/resources/
├── application.properties
└── my-templates/                # โฟลเดอร์ template แบบ custom (เดิมคือ custom-templates/)
    ├── home.html
    └── about.html
```

## แนวคิดหลัก: Custom ViewResolver

ปกติ Spring Boot + Thymeleaf จะมองหาไฟล์ HTML ในโฟลเดอร์ `src/main/resources/templates/` โดยอัตโนมัติ (default ViewResolver)

โปรเจกต์นี้สร้าง **ViewResolver ของตัวเอง** ผ่าน `ThymeleafConfig.java` เพื่อเปลี่ยนโฟลเดอร์ต้นทางเป็น `my-templates/` แทน โดยกำหนดผ่าน `resolver.setPrefix("classpath:/my-templates/")`

**ลำดับการทำงาน (Browser → HTML Response):**

1. Browser ส่ง HTTP GET request เช่น `http://localhost:8080/`
2. `DispatcherServlet` รับ request และใช้ `HandlerMapping` หา Controller ที่ตรงกับ URL
3. `HomeController` ทำงาน คืนค่า logical view name เช่น `"home"`
4. `DispatcherServlet` ส่งชื่อ view นี้ให้ `ViewResolver` (ตัวที่ config เอง)
5. ViewResolver ต่อ `prefix + ชื่อ view + suffix` → ได้ path เต็ม เช่น `classpath:/my-templates/home.html`
6. `SpringTemplateEngine` โหลดไฟล์และ render เป็น HTML โดยรวมข้อมูลจาก Model
7. HTML ที่ render เสร็จถูกส่งกลับไปยัง Browser

## วิธีติดตั้งและรัน

### 1. ติดตั้ง dependency (Maven)

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>
</dependencies>
```

### 2. รันโปรเจกต์ (PowerShell)

```powershell
.\mvnw.cmd spring-boot:run
```

### 3. เข้าใช้งาน

| Route | คำอธิบาย |
|---|---|
| `http://localhost:8080/` | หน้า Home แสดงชื่อ-รหัสนักศึกษา |
| `http://localhost:8080/about` | หน้า About แสดงข้อความแนะนำตัว |

> หากเปลี่ยน `server.port=9090` ใน `application.properties` ให้ใช้ `http://localhost:9090/` แทน

## ตัวอย่างโค้ดสำคัญ

**ThymeleafConfig.java**
```java
@Configuration
public class ThymeleafConfig {

    @Bean
    public SpringResourceTemplateResolver templateResolver() {
        SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
        resolver.setPrefix("classpath:/my-templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);
        return resolver;
    }

    @Bean
    public SpringTemplateEngine templateEngine() {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templateResolver());
        return engine;
    }

    @Bean
    public ThymeleafViewResolver viewResolver() {
        ThymeleafViewResolver resolver = new ThymeleafViewResolver();
        resolver.setTemplateEngine(templateEngine());
        return resolver;
    }
}
```

**HomeController.java**
```java
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("message", "จิรภัทร สีสาร");
        model.addAttribute("studentId", "673380574-5");
        return "home";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("intro",
            "สวัสดีครับ ผมชื่อ จิรภัทร สีสาร รหัสนักศึกษา 673380574-5 " +
            "กำลังศึกษาสาขา Software Engineering วิชา Principles of Software Design");
        return "about";
    }
}
```

## สิ่งที่ได้เรียนรู้จากแล็ปนี้

- **ViewResolver** ทำหน้าที่แปลง logical view name (string ที่ Controller คืนค่า) ให้กลายเป็น path ของไฟล์ view จริง
- **DispatcherServlet** เป็นตัวกลางที่เรียกใช้ ViewResolver โดยอัตโนมัติหลัง Controller ทำงานเสร็จ
- การแยก ViewResolver ออกจาก Controller สอดคล้องกับหลัก **Separation of Concerns** (แต่ละส่วนมีหน้าที่ชัดเจน) และ **Dependency Inversion** (Controller ไม่ผูกติดกับรายละเอียดการ resolve view)
- การเพิ่ม view ใหม่ (เช่น `about`) ทำได้ง่ายโดยไม่ต้องแก้ ViewResolver configuration เลย — แค่เพิ่ม Controller method และไฟล์ template ในโฟลเดอร์เดิม
- การเปลี่ยนโฟลเดอร์ template (เช่นจาก `custom-templates/` เป็น `my-templates/`) ทำได้โดยแก้แค่จุดเดียวคือ `prefix` ใน config โดยไม่กระทบ Controller
