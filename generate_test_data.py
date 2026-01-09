#!/usr/bin/env python3
"""
Generate test CSV files for BAL addresses
Simulates daily changes in address data
"""

import csv
import random
import gzip
from datetime import datetime, timedelta
import os

# Sample French departments and communes
DEPARTMENTS = {
    '75': 'Paris',
    '69': 'Lyon',
    '13': 'Marseille',
    '31': 'Toulouse',
    '44': 'Nantes',
    '33': 'Bordeaux',
    '59': 'Lille',
    '67': 'Strasbourg',
    '35': 'Rennes',
    '34': 'Montpellier'
}

STREET_NAMES = [
    'Rue de la République', 'Avenue des Champs', 'Boulevard Victor Hugo',
    'Place de la Mairie', 'Rue Jean Jaurès', 'Avenue de la Liberté',
    'Rue du Commerce', 'Boulevard Gambetta', 'Rue Nationale',
    'Avenue Foch', 'Rue Saint-Martin', 'Place du Marché'
]

def generate_id(dept, commune_num, street_num, house_num):
    """Generate a unique ID for an address"""
    return f"{dept}{commune_num:03d}_{street_num:04d}_{house_num:04d}"

def generate_address(dept_code, dept_name, idx):
    """Generate a single address record"""
    commune_num = random.randint(1, 50)
    street_num = random.randint(1, 200)
    house_num = random.randint(1, 100)
    
    id_val = generate_id(dept_code, commune_num, street_num, house_num)
    
    return {
        'id': id_val,
        'id_fantoir': f"{dept_code}{commune_num:03d}{street_num:04d}",
        'numero': str(house_num),
        'rep': random.choice(['', 'bis', 'ter', '']),
        'nom_voie': random.choice(STREET_NAMES),
        'code_postal': f"{dept_code}{random.randint(0, 999):03d}",
        'code_insee': f"{dept_code}{commune_num:03d}",
        'nom_commune': f"{dept_name} {commune_num}",
        'code_insee_ancienne_commune': '',
        'nom_ancienne_commune': '',
        'x': str(random.uniform(100000, 1000000)),
        'y': str(random.uniform(6000000, 7000000)),
        'lon': str(random.uniform(-5, 10)),
        'lat': str(random.uniform(42, 51)),
        'type_position': random.choice(['entrée', 'délivrance postale', 'interpolation']),
        'alias': '',
        'nom_ld': '',
        'libelle_acheminement': f"{dept_name.upper()} {commune_num}",
        'nom_afnor': random.choice(STREET_NAMES).upper(),
        'source_position': 'ban',
        'source_nom_voie': 'ban',
        'certification_commune': '1',
        'cad_parcelles': f"{dept_code}{commune_num:03d}AB{random.randint(1,999):04d}"
    }

def generate_dataset(num_records=10000):
    """Generate a dataset of addresses"""
    addresses = []
    dept_items = list(DEPARTMENTS.items())
    
    for i in range(num_records):
        dept_code, dept_name = random.choice(dept_items)
        addresses.append(generate_address(dept_code, dept_name, i))
    
    return addresses

def modify_dataset(previous_addresses, change_rate=0.05):
    """
    Modify a dataset to simulate daily changes
    - change_rate: percentage of records to modify (insert/update/delete)
    """
    addresses = previous_addresses.copy()
    num_changes = int(len(addresses) * change_rate)
    
    # Random deletions (20% of changes)
    num_deletions = int(num_changes * 0.2)
    if num_deletions > 0 and len(addresses) > num_deletions:
        for _ in range(num_deletions):
            if addresses:
                addresses.pop(random.randint(0, len(addresses) - 1))
    
    # Random updates (50% of changes)
    num_updates = int(num_changes * 0.5)
    for _ in range(num_updates):
        if addresses:
            idx = random.randint(0, len(addresses) - 1)
            # Modify street name or house number
            addresses[idx]['nom_voie'] = random.choice(STREET_NAMES)
            addresses[idx]['numero'] = str(random.randint(1, 100))
    
    # Random insertions (30% of changes)
    num_insertions = int(num_changes * 0.3)
    dept_items = list(DEPARTMENTS.items())
    for i in range(num_insertions):
        dept_code, dept_name = random.choice(dept_items)
        new_id = len(addresses) + i + 1000
        addresses.append(generate_address(dept_code, dept_name, new_id))
    
    return addresses

def write_csv(addresses, filename):
    """Write addresses to CSV file"""
    fieldnames = [
        'id', 'id_fantoir', 'numero', 'rep', 'nom_voie', 'code_postal',
        'code_insee', 'nom_commune', 'code_insee_ancienne_commune',
        'nom_ancienne_commune', 'x', 'y', 'lon', 'lat', 'type_position',
        'alias', 'nom_ld', 'libelle_acheminement', 'nom_afnor',
        'source_position', 'source_nom_voie', 'certification_commune',
        'cad_parcelles'
    ]
    
    # Determine if we should gzip
    if filename.endswith('.gz'):
        f = gzip.open(filename, 'wt', encoding='utf-8', newline='')
    else:
        f = open(filename, 'w', encoding='utf-8', newline='')
    
    try:
        writer = csv.DictWriter(f, fieldnames=fieldnames, delimiter=';')
        writer.writeheader()
        writer.writerows(addresses)
    finally:
        f.close()

def main():
    """Generate test data for 50 days"""
    output_dir = 'test-data'
    os.makedirs(output_dir, exist_ok=True)
    
    # Generate initial dataset
    print("Generating initial dataset...")
    addresses = generate_dataset(num_records=5000)
    
    start_date = datetime(2025, 1, 1)
    
    for day in range(50):
        current_date = start_date + timedelta(days=day)
        date_str = current_date.strftime('%Y-%m-%d')
        
        # Modify dataset to simulate daily changes
        if day > 0:
            addresses = modify_dataset(addresses, change_rate=0.03)
        
        filename = f"{output_dir}/dump-{date_str}.csv"
        write_csv(addresses, filename)
        print(f"Generated: {filename} ({len(addresses)} records)")
    
    print(f"\nTest data generation complete!")
    print(f"Generated 50 CSV files in {output_dir}/")

if __name__ == '__main__':
    main()
