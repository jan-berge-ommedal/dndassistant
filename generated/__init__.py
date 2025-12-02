import sys
import os

# fix stupid code generation limitation https://github.com/protocolbuffers/protobuf/issues/2283
sys.path.insert(0, os.path.abspath(os.path.dirname(__file__)))