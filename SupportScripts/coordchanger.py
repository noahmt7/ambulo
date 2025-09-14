"""
Title: Converting DOC NZTM coordinates into longitude and latitude
Author: Archer Simpson
Year: 2025
"""

from pyproj import Transformer
import os
import csv

# NZTM2000 -> WGS84. Disclosure this line was written by ChatGPT
transformer = Transformer.from_crs("EPSG:2193", "EPSG:4326", always_xy=True)

def main():
    reading = "DOC_Walking_Coords_NZTM.csv"
    writing = "DOC_Walking_Coords_Longlat.csv"
    filepath_read = os.path.join(os.path.dirname(__file__), reading)
    filepath_write = os.path.join(os.path.dirname(__file__), writing)

    with open(filepath_read, encoding="utf-8-sig", newline="") as infile, \
         open(filepath_write, mode="w", newline="", encoding="utf-8") as outfile:

        reader = csv.reader(infile)
        writer = csv.writer(outfile)

        # Skip original header
        next(reader, None)

        for line in reader:
            try:
                x, y = float(line[0].strip()), float(line[1].strip())
                # This line here is responsible for the conversion of units
                lon, lat = transformer.transform(x, y)
                writer.writerow([lon, lat])
            except ValueError:
                # skip bad rows
                continue

if __name__ == "__main__":
    main()
