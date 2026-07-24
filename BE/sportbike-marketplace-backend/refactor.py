import os
import re

SERVICE_DIR = r"D:\university\SWD392\finalproject\BE\sportbike-marketplace-backend\src\main\java\com\sportbike\marketplace\service"
IMPL_DIR = os.path.join(SERVICE_DIR, "impl")

os.makedirs(IMPL_DIR, exist_ok=True)

def process_file(file_path):
    if not file_path.endswith("Service.java"):
        return
        
    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()

    filename = os.path.basename(file_path)
    class_name = filename.replace(".java", "")
    
    # Check if it's already an interface
    if f"interface {class_name}" in content:
        print(f"Skipping {class_name}, already an interface.")
        return

    imports = []
    for line in content.split('\n'):
        if line.startswith('import '):
            imports.append(line)
            
    package_decl = "package com.sportbike.marketplace.service;"

    # Find the class declaration to replace it
    class_decl_pattern = r"(public\s+(?:abstract\s+)?class\s+" + class_name + r")(\s*(?:implements\s+[^{]+)?)\s*\{"
    match = re.search(class_decl_pattern, content)
    
    if not match:
        print(f"Could not find class declaration for {class_name}")
        return
        
    # The new class declaration for the impl file
    new_class_decl = f"@org.springframework.stereotype.Service\npublic class {class_name}Impl implements {class_name} {{"
    
    # Extract method signatures
    method_pattern = r"(?s)(\s+)(@\w+(?:\([^)]*\))?\s*)*public\s+(?!class\s)(?!interface\s)(?:<[^>]+>\s+)?([\w\<\>\[\]\.\?\,\s]+)\s+(\w+)\s*\((.*?)\)\s*(?:throws\s+[\w\,\s]+)?\{"
    
    interface_methods = []
    
    for m in re.finditer(method_pattern, content):
        indent = m.group(1)
        annotations = m.group(2) or ""
        return_type = m.group(3).strip()
        method_name = m.group(4).strip()
        args = m.group(5).strip()
        
        if method_name == class_name:
            continue
            
        full_match = m.group(0)
        
        sig = full_match.replace("public ", "").strip()
        if sig.endswith("{"):
            sig = sig[:-1].strip() + ";"
            
        clean_sig = f"    {return_type} {method_name}({args});"
        interface_methods.append(clean_sig)

    interface_content = f"{package_decl}\n\n"
    if imports:
        interface_content += "\n".join(imports) + "\n\n"
        
    interface_content += f"public interface {class_name} {{\n"
    interface_content += "\n".join(interface_methods)
    interface_content += "\n}\n"
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(interface_content)
        
    impl_content = content.replace("package com.sportbike.marketplace.service;", "package com.sportbike.marketplace.service.impl;")
    import_statement = f"import com.sportbike.marketplace.service.{class_name};\n"
    
    # We should also remove @Service from the impl file if it's there (we added it in the class decl, wait, let's just let it be, but multiple @Service is bad)
    # Actually, it's safer to just replace class declaration and add import. The existing @Service is above the class declaration.
    # Let's adjust new_class_decl to just be public class...
    new_class_decl_simple = f"public class {class_name}Impl implements {class_name} {{"
    
    impl_content = impl_content.replace(
        "package com.sportbike.marketplace.service.impl;", 
        f"package com.sportbike.marketplace.service.impl;\n\n{import_statement}"
    )
    
    impl_content = re.sub(class_decl_pattern, new_class_decl_simple, impl_content, count=1)
    
    impl_file_path = os.path.join(IMPL_DIR, f"{class_name}Impl.java")
    
    with open(impl_file_path, "w", encoding="utf-8") as f:
        f.write(impl_content)

    print(f"Processed {class_name}")

for filename in os.listdir(SERVICE_DIR):
    filepath = os.path.join(SERVICE_DIR, filename)
    if os.path.isfile(filepath):
        process_file(filepath)
