-- ---------------------------------------------------------------------------
-- V4: демонстрационные карточки сотрудников.
-- Подразделение выбирается подзапросом по наименованию, поэтому скрипт не
-- зависит от конкретных значений суррогатных ключей.
-- V4: 演示员工卡片。
-- 部门按名称用子查询选取，因此脚本不
-- 依赖代理键的具体取值。
-- ---------------------------------------------------------------------------

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Иванов', 'Иван', 'Иванович', 'Руководитель отдела разработки', 'i.ivanov@company.ru',
       '+7 900 100-10-01', date '2018-03-12',
       (select id from departments where name = 'Отдел разработки')
where not exists (select 1 from employees where email = 'i.ivanov@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Петрова', 'Мария', 'Сергеевна', 'Ведущий программист', 'm.petrova@company.ru',
       '+7 900 100-10-02', date '2019-08-01',
       (select id from departments where name = 'Отдел разработки')
where not exists (select 1 from employees where email = 'm.petrova@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Сидоров', 'Алексей', 'Петрович', 'Программист', 'a.sidorov@company.ru',
       '+7 900 100-10-03', date '2021-02-15',
       (select id from departments where name = 'Отдел разработки')
where not exists (select 1 from employees where email = 'a.sidorov@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Кузнецова', 'Ольга', 'Андреевна', 'Тестировщик', 'o.kuznecova@company.ru',
       '+7 900 100-10-04', date '2022-06-20',
       (select id from departments where name = 'Отдел разработки')
where not exists (select 1 from employees where email = 'o.kuznecova@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Смирнов', 'Дмитрий', 'Олегович', 'Системный администратор', 'd.smirnov@company.ru',
       '+7 900 100-10-05', date '2020-11-03',
       (select id from departments where name = 'Отдел разработки')
where not exists (select 1 from employees where email = 'd.smirnov@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Тимофеев', 'Роман', 'Юрьевич', 'Аналитик', 'r.timofeev@company.ru',
       '+7 900 100-10-06', date '2024-02-05',
       (select id from departments where name = 'Отдел разработки')
where not exists (select 1 from employees where email = 'r.timofeev@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Волкова', 'Анна', 'Викторовна', 'Менеджер по персоналу', 'a.volkova@company.ru',
       '+7 900 100-20-01', date '2017-05-22',
       (select id from departments where name = 'Отдел кадров')
where not exists (select 1 from employees where email = 'a.volkova@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Морозов', 'Сергей', 'Николаевич', 'Рекрутер', 's.morozov@company.ru',
       '+7 900 100-20-02', date '2023-01-09',
       (select id from departments where name = 'Отдел кадров')
where not exists (select 1 from employees where email = 's.morozov@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Григорьева', 'Светлана', 'Петровна', 'Делопроизводитель', 's.grigoreva@company.ru',
       cast(null as varchar(20)), date '2015-12-01',
       (select id from departments where name = 'Отдел кадров')
where not exists (select 1 from employees where email = 's.grigoreva@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Новикова', 'Елена', 'Дмитриевна', 'Главный бухгалтер', 'e.novikova@company.ru',
       '+7 900 100-30-01', date '2016-09-05',
       (select id from departments where name = 'Бухгалтерия')
where not exists (select 1 from employees where email = 'e.novikova@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Фёдоров', 'Павел', 'Андреевич', 'Бухгалтер', 'p.fedorov@company.ru',
       '+7 900 100-30-02', date '2021-10-11',
       (select id from departments where name = 'Бухгалтерия')
where not exists (select 1 from employees where email = 'p.fedorov@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Соколова', 'Татьяна', 'Игоревна', 'Экономист', 't.sokolova@company.ru',
       '+7 900 100-30-03', date '2020-04-17',
       (select id from departments where name = 'Бухгалтерия')
where not exists (select 1 from employees where email = 't.sokolova@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Лебедев', 'Артём', 'Валерьевич', 'Руководитель отдела продаж', 'a.lebedev@company.ru',
       '+7 900 100-40-01', date '2019-07-01',
       (select id from departments where name = 'Отдел продаж')
where not exists (select 1 from employees where email = 'a.lebedev@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Козлов', 'Игорь', 'Сергеевич', 'Менеджер по продажам', 'i.kozlov@company.ru',
       '+7 900 100-40-02', date '2022-03-14',
       (select id from departments where name = 'Отдел продаж')
where not exists (select 1 from employees where email = 'i.kozlov@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Егорова', 'Наталья', 'Александровна', 'Менеджер по продажам', 'n.egorova@company.ru',
       '+7 900 100-40-03', date '2023-09-25',
       (select id from departments where name = 'Отдел продаж')
where not exists (select 1 from employees where email = 'n.egorova@company.ru');

insert into employees (last_name, first_name, middle_name, position, email, phone, hire_date, department_id)
select 'Белов', 'Максим', 'Олегович', 'Стажёр отдела продаж', 'm.belov@company.ru',
       '+7 900 100-40-04', cast(null as date),
       (select id from departments where name = 'Отдел продаж')
where not exists (select 1 from employees where email = 'm.belov@company.ru');
