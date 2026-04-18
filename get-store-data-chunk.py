#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import argparse
import sys

AID = 'FF43564D204D616E6167657201'

parser = argparse.ArgumentParser(description='Generate the STORE DATA chunk for setting the PIN')
parser.add_argument('-s', '--simple', action='store_true', help='Do not output the full command')
parser.add_argument('-t', '--tries', type=int, default=3, help='Number of tries (default %(default)s)')
parser.add_argument('-f', '--force', action='store_true', help='Allow non-numerical PIN')
parser.add_argument('pin', metavar='PIN', help='PIN code')
args = parser.parse_args()

is_numerical = all(c in '0123456789' for c in args.pin)

if not is_numerical and not args.force:
	sys.exit('Non-alphanumerical PIN given, use --force to allow it')

encoded_pin = args.pin.encode('utf-8')

if len(encoded_pin) >= 256:
	sys.exit('PIN too long')

if args.tries >= 256:
	sys.exit('Too many tries')

chunk = bytes((len(encoded_pin), args.tries)) + encoded_pin

if args.simple:
	print(chunk.hex().upper())

else:
	print('Command to run:')
	print(f"\tgp --personalize {AID} --store-data {chunk.hex().upper()}")
