"""
Title: Cleaning DOC dataset, in particular the completion time field originally a string with various indications of the time to complete
a given track has been converted into an integer 
Author: Archer Simpson 
Year: 2025
"""

import os
import csv
import codecs
import re
import sys


def main():
    reading = "DOC_Walking_Experiences_Cleaningv2.csv"
    writing = "DOC_Walking_Experiences_CLEANEDv2_FINAL.csv"
    # The following two lines find the file paths of the two csv's above
    filepath_read = os.path.join(os.path.dirname(__file__), reading)
    filepath_write = os.path.join(os.path.dirname(__file__), writing)

    i = 0
    # The errors='replace' parameter below specifies that if there is an error encoding/decoding a character within the dataset then 
    # rather then throwing an exception, the character is replaced with a placeholder character i.e. ?
    with open(filepath_read, encoding="utf-8", errors='replace') as infile, \
        open(filepath_write, mode="w", newline="", encoding="utf-8", errors='replace') as outfile:

        reader = csv.reader(infile)
        writer = csv.writer(outfile)
        # Multiplier is useful for when a track says 'one way' as we have decided to display return times, so you need to double any times
        # which have been given as one way
        multiplier = 1

        for line in reader:
            i += 1
            completion = line[3]

            # Skipping the data header
            if re.match(r"Completion time", completion) is not None:
                continue

            if re.match(r"one way", completion) is not None:
                multiplier = 2

            # This substitution allows the keyword 'to' to be interpretated as a range of values. We then take the upper value of this range
            if re.search(r" to ", completion) is not None:
                completion = re.sub(r" to ", "-", completion)

            # The symbol for or '|' is also mapped to an interval
            if re.search(r" \| ", completion) is not None:
                completion = re.sub(r" \| ", "-", completion)

            # There were a couple instances of this wierd character whcih was used in the context of a range
            if re.search(r"–", completion) is not None:
                completion = re.sub(r"–", "-", completion)

            if re.search(r"\+", completion) is not None:
                completion = re.sub(r"\+", "", completion)

            # Taking the upper bounds of a value when given a range
            range_match = re.search(r".+-.+", completion)
            if range_match is not None:
                match_substring = completion[range_match.start():range_match.end()]
                bounds = match_substring.split("-")
                completion = re.sub(r".+-.+", str(bounds[1]), completion)

            # Convert X.x hr into decimal representing minutes
            hr_match = re.search(r".\.. hrs?", completion)
            if hr_match is not None:
                match_substring = completion[hr_match.start():hr_match.end()]
                time = match_substring.split()[0]
                time_split = time.split(".")
                completion = re.sub(r".\.. hrs?", str(int(float(time_split[0]) * 60 + float(time_split[1]))), completion)

            # Convert X hr into decimal representing minutes
            hr_match = re.search(r"[0-9]?. hrs?", completion)
            if hr_match is not None:
                match_substring = completion[hr_match.start():hr_match.end()]
                hours = match_substring.split()[0]
                completion = re.sub(r"[0-9]?. hrs?", str(int(hours) * 60), completion)

            # Convert X hours into decimal representing minutes
            hr_match = re.search(r"[0-9]?. hours?", completion)
            if hr_match is not None:
                match_substring = completion[hr_match.start():hr_match.end()]
                hours = match_substring.split()[0]
                completion = re.sub(r"[0-9]?. hours?", str(int(hours) * 60), completion)

            # Remove minutes suffix 'min'
            min_match = re.search(r"[0-9]?. min", completion)
            if min_match is not None:
                match_substring = completion[min_match.start():min_match.end()]
                mins = match_substring.split()[0]
                completion = re.sub(r"[0-9]?. min.*", str(mins), completion)

            # Remove minutes suffix 'm'
            m_match = re.search(r"[0-9]?. m", completion)
            if m_match is not None:
                match_substring = completion[m_match.start():m_match.end()]
                mins = match_substring.split()[0]
                completion = re.sub(r"[0-9]?. m.*", str(mins), completion)

            # Convert days to minutes (assuming 8 hours per day = 480 minutes)
            days_match = re.search(r". days.*", completion)
            if days_match is not None:
                match_substring = completion[days_match.start():days_match.end()]
                days = match_substring.split()[0]
                completion = re.sub(r". days.*", str(int(days) * 480), completion)

            # Strip out letters
            if re.search(r"[a-z|A-Z]+", completion) is not None:
                completion = re.sub(r"[a-z|A-Z]+", "", completion)

            # Match opening and closing paranthesis
            if re.search(r",|\(|\)|:|'", completion) is not None:
                completion = re.sub(r",|\(|\)|:|'", "", completion)

            if re.search(r" +", completion) is not None:
                completion = re.sub(r" +", " ", completion)

            # This search and sub essentially takes two minute values and adds them together. This occurs in cases like '1 hr 30 min'
            # because it is converted to '60 30' before it is then added together here
            add_match = re.search(r"[0-9]+ [0-9]+", completion)
            if add_match is not None:
                match_substring = completion[add_match.start():add_match.end()]
                times = match_substring.split()
                completion = re.sub(r"[0-9]+ [0-9]+", str(int(times[0]) + int(times[1])), completion)

            # Match empty cell
            if completion.strip() == "":
                completion = "0"

            if multiplier != 1:
                completion = str(int(completion) * 2)
                multiplier = 1
            
            line[3] = completion.strip()
            writer.writerow(line)


main()
