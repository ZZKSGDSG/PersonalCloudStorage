import requests
import os

# 后端API地址
API_URL = 'http://localhost:8080/api/books'

# 测试书籍信息
title = '测试书籍1'
author = '测试作者1'
user_id = 1

# 测试文件路径
file_path = 'test_book1.txt'

# 准备文件数据
with open(file_path, 'rb') as f:
    files = {'file': (os.path.basename(file_path), f)}
    data = {
        'title': title,
        'author': author,
        'userId': user_id
    }
    
    # 发送POST请求
    response = requests.post(API_URL, data=data, files=files)
    
    # 打印响应结果
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")

# 测试获取书籍列表
response = requests.get(f"{API_URL}?userId={user_id}")
print(f"\n获取书籍列表:")
print(f"Status code: {response.status_code}")
print(f"Response: {response.json()}")