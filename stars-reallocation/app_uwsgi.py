from app_server import create_app
import sys

flask_app = create_app(sys.argv[1])
