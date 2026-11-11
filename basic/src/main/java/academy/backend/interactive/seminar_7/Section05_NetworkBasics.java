package academy.backend.interactive.seminar_7;

/// # HTTP - Основы
///
/// ![](./doc-files/s05_client_server.png)
///
/// ![](./doc-files/s05_diagram.png)
/// - Клиент формирует запрос и отправляет его по сети, а затем ждёт ответа.
/// - Сервер принимает запрос, обрабатывает его и формирует ответ с данными.
///
/// Обмен идёт поверх TCP, который доставляет байты по порядку.
///
/// # Структура HTTP-запроса
///
/// ```http
/// POST /v1/books?language=ru HTTP/1.1
/// Host: api.example.test
/// Accept: application/json
/// Content-Type: application/json
/// Authorization: Bearer secret-token
///
/// {"title":"The Little Prince","year":1943}
/// ```
///
/// - **Стартовая строка**: метод, цель запроса и версия протокола.
///     - **Метод** описывает действие:
///         - `GET` — получить
///         - `POST` — создать,
///         - `PUT` — заменить,
///         - `DELETE` — удалить.
///     - **Цель** содержит путь `/v1/books` и необязательные query-параметры, например `?language=ru`.
/// - **Заголовки** — пары «имя: значение».
///     - `Host` задаёт адрес сервера,
///     - `Authorization` передаёт учётные данные,
///     - `Accept` — желаемый формат ответа.
///     - `Content-Type` сообщает формат тела запроса или ответа. Например, `application/json`, `text/plain` или `image/bmp`.
/// - После пустой строки может идти **тело**. У `GET` оно обычно отсутствует, а `POST` может передать JSON или другие данные.
///
/// # Структура HTTP-ответа
///
/// ```http
/// HTTP/1.1 201 Created
/// Content-Type: application/json
/// Location: /v1/books/42
///
/// {"id":42,"title":"The Little Prince","year":1943}
/// ```
///
/// - Стартовая строка ответа содержит версию протокола и код состояния:
///   - [`200 OK`](https://http.cat/status/200) — успешное чтение,
///   - [`201 Created`](https://http.cat/status/201) — создан объект,
///   - [`404 Not Found`](https://http.cat/status/404) — объект не найден,
///   - [`500 Internal Server Error`](https://http.cat/status/500) — ошибка сервера.
///  - Заголовок `Location` сообщает адрес созданного объекта, а тело содержит его представление.
public class Section05_NetworkBasics {
}
