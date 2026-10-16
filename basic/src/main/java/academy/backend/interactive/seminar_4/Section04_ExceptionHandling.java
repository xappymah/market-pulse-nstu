package academy.backend.interactive.seminar_4;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

/// # Обработка исключений
///
/// ![Интро](./doc-files/s04_intro.png)
///
/// - try-catch
/// - finally
/// - try-with-resources
/// - exception plague
/// - multi-catch
public class Section04_ExceptionHandling {

    /// ## try-catch
    ///
    /// ![try-catch](./doc-files/s04_try_catch.png)
    static class TryCatchSample {
        public static void main(String... args) {
            try {
                FileReader fr = new FileReader("abcdef");
            } catch (FileNotFoundException e) {
                System.out.println("Поймали 1: " + e.getMessage());
                e.printStackTrace();
            } catch (Exception e) {
                System.out.println("Поймали 2: " + e.getMessage());
                e.printStackTrace();
            } catch (Throwable e) {
                System.out.println("Поймали 3: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /// ## finally
    ///
    /// ![try-catch](./doc-files/s04_finally.png)
    static class FinallySample {
        public static void main(String... args) {
            try {
                FileReader fr = new FileReader("abcdef");
            } catch (FileNotFoundException e) {
                System.out.println("Поймали 1: " + e.getMessage());
                e.printStackTrace();
            } catch (Exception e) {
                System.out.println("Поймали 2: " + e.getMessage());
                e.printStackTrace();
            } catch (Throwable e) {
                System.out.println("Поймали 3: " + e.getMessage());
                e.printStackTrace();
            } finally {
                System.out.println("Отработает в любом случае");
            }
        }
    }

    /// ## try-with-resources
    ///
    /// ![try-with-resources](./doc-files/s04_try_with_resources.png)
    static class TryWithResourcesSample {
        private static class MyAuto implements AutoCloseable {
            @Override
            public void close() {
                System.out.println("Закрыт");
            }
        }

        public static void main(String... args) {
            try (MyAuto my = new MyAuto()) {
                System.out.println("Используем ресурс");
            }

            System.out.println("Открываем разные ресурсы");
            try (MyAuto my2 = new MyAuto();
                 FileReader fr = new FileReader("abcdef")
            ) {
                System.out.println(fr.readAllAsString());
            } catch (FileNotFoundException e) {
                // ignore
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
    }

    /// # Необработанные checked (throws-чума)
    ///
    /// ![unhandled checked](./doc-files/s04_checked_plague.png)
    static class UnhandledCheckedSample {

        static void m1() throws FileNotFoundException {
            var f = new FileReader("asd");
        }

        static void m2() throws FileNotFoundException, ClassNotFoundException {
            m1();
            var f = Class.forName("qwe");
        }

        static void m3() throws InterruptedException {
            Thread.sleep(0);
        }

        public static void main(String... args) throws ClassNotFoundException {
            try {
                m1();
                m2();
                m3();
            } catch (FileNotFoundException e) {
                // обработка 1
            } catch (InterruptedException e) {
                // обработка 2
            }
        }
    }

    /// # Multi-catch
    ///
    /// ![мульти-catch](./doc-files/s04_multicatch.png)
    static class MultiCatchSample {

        static void m1() throws FileNotFoundException {
            var f = new FileReader("asd");
        }

        static void m2() throws FileNotFoundException, ClassNotFoundException {
            m1();
            var f = Class.forName("qwe");
        }

        static void m3() throws InterruptedException {
            Thread.sleep(0);
        }

        public static void main(String... args) {
            try {
                m1();
                m2();
                m3();
            } catch (FileNotFoundException e) {
                // обработка 1
            } catch (InterruptedException | ClassNotFoundException | NullPointerException e) {
                // обработка 2
            }
        }
    }
}
