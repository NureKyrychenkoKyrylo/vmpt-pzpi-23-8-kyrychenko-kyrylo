def print_minimum(a, b, c):
    minimum = a

    if b < minimum:
        minimum = b

    if c < minimum:
        minimum = c

    print(minimum)


def reverse_string(text):
    reversed_text = ""

    for char in text:
        reversed_text = char + reversed_text

    return reversed_text

a = float(input("a = "))
b = float(input("b = "))
c = float(input("c = "))
print_minimum(a, b, c)

text = input("text = ")
print(reverse_string(text))
