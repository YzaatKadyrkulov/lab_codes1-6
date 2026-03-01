# Comment
# print("Result: ", 7, 15, sep="", end="!\n")
# print("Second \" line")
# print('Second " l\tin\ne')
# print("Result: ", 5 ** 2)
# print("Result: ", 3 / 2)  # вывод с округлением
# print("Result: ", 5 // 2) # вывод без округления
# print("Result: ", min(1,2,3,4,8))
# print("Result: ", max(1,2,3,4,8))
# print("Result: ", abs(-5)) # находит число по модулям вывод 5
# print("Result: ", pow(6, 4)) # аналог двух звездочек
# print("Result: ", round(6 / 4)) # result:2
# input("Введие свой возразст: ") # помогает получить значения от пользователя
# number = 5
# print("Result: ", number)

# del number # директива del директива
#
# number = 7
# print("Result: ", number)
#
# word = "Result:"
# boolean = False # не строка

# print(word + boolean)  # в строку нельзя добавлять тип

# print(str(number))

# num1 = int(input("Введите первое число: "))
# num2 = int(input("Введите второе число: "))
#
# print("Result: ", num1 + num2)
# print("Result: ", num1 - num2)
# print("Result: ", num1 * num2)
# print("Result: ", num1 / num2)
# print("Result: ", num1 ** num2)
# print("Result: ", num1 // num2)

# word = "Hi"
# print(word * 2)

# сверху переманная word = "Hi" после нее мы пишем на ту же переменную True
# слово Hi удаляется с помощью директивы del под капотом дальше происходит создание
# создание новой переменной

# word = True

# user_data = int(input("Введите число:"))

# Здесь очень важно следить за пробелами, отступами, потому что именно за счет них
# указывается вложенность, указывается какой код к чему принадлежит

# isHappy = False
#
# if isHappy:
#     print("User is happy")
# elif user_data == 5: #промежуточный оператор он всегда записывается между if and else
#     print("Number is 5")
# else:
#     print("User is unhappy")

# if user_data != 5:
#     print("We are here")
#     if user_data > 5:
#         print("Number is bigger than 5")

# data = input()
#
# number = 5 if data == "Five" else 0 # тернарное операция зап в одну строку
#
# print(number)

# for i in range(1, 6, 2): #указываем начальное, конечное, 6 и определенный шаг
#     print(i)

# count = 5
# word = "Hello world"
# for i in word:
#     if i == "l":
#         count += 1
#
# print("Count:", count)


# while count < 15:
#     print(count)
#     count += 2

# isHasCar = True
#
# while isHasCar:
#     if input("Enter data: ") == "Stop":
#         isHasCar = False

# for i in range(1, 11):
#     if i == 5:
#         break
#
#     if i % 2 == 0:
#         continue
#
#     print(i)

# found = None
# for i in "hello":
#     if i == "r":
#         found = True
#         break
# else:
#     found = False
#
# print(found)

# nums = [1, 2, 3, 4, 5, True, "Hello", 234.3]
#
# nums[0] = 50
# nums[5] = False

# print(nums[-1]) # выходит последний элемент 234.3

# numbers = [1, 2, 3, 4, 5]
#
# numbers.append(100)
# numbers.insert(1, True) #True аналогично значению 1

# for удобен для перебора списков, а while когда есть некое условие
# b = [5, 6, 7]
# numbers.extend(b)
# numbers.sort()
#
# print(numbers)

# n = int(input("Enter length: "))
#
# user_list = []
#
# i = 0
# while i < n:
#     string ="Enter element #" + str(i + 1) + ": "
#     user_list.append(input(string))
#     i += 1
#
# print(user_list)

word = "Yzaat"
print(word.isupper()) #Возвращает true or false
print(word.islower()) #Возвращает true or false
print(word.lower()) #Приводит весь текст к нижнему регистру
print(word.capitalize()) #Приводит каждый первый символ любой  к верхнему регистру
# А все остальные символы они будут нижнемы
print(word.find('z')) #выводит индекс числа