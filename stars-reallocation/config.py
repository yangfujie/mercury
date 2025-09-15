import yaml, time
import apollo_client

CONFIG_SERVER_URL_TEST = "http://apollo-config.global-base.tc-jp1.huobiapps.com:80"
CONFIG_SERVER_URL_ONLINE = "http://apollo-config.system-service.apne-1.huobiapps.com:80"
NAMESPACE_TEST   = "config_test.yaml"
# NAMESPACE_ONLINE = "remote_config.base.yaml"
CLUSTER_TEST = 'global-base'
CLUSTER_ONLINE = 'prd8'


class Config():
    app_id = "stars-reallocation"
    use_remote_config = None
    config_origin = None
    config_server_url = None
    namespace = None
    cluster = None
    local_config_file = None
    mode = None
    all = {}

    @staticmethod
    def read_file_yaml(path):
        with open(path, 'rb') as f:
            cf = f.read()
            cf = yaml.load(cf, Loader=yaml.CLoader)
            return cf

    @staticmethod
    def get_local_origin():
        return Config.read_file_yaml(Config.local_config_file)

    @staticmethod
    def get_remote_origin():
        client = apollo_client.ApolloClient(app_id=Config.app_id, cluster=Config.cluster,
                                            config_server_url=Config.config_server_url)
        # client.start()
        return client

    @staticmethod
    def get(key, defaultvalue=None):
        if Config.use_remote_config is None:
            raise (ValueError("use_remote_config : ", Config.use_remote_config))
        if Config.config_origin is None:
            if Config.use_remote_config is True:
                Config.config_origin = Config.get_remote_origin()
            else:
                Config.config_origin = Config.get_local_origin()
        if Config.use_remote_config is True:
            return Config.config_origin.get_value(key, defaultvalue, Config.namespace)
        else:
            return Config.config_origin.get(key, defaultvalue)

    @staticmethod
    def get_list(key):
        res = []
        for i in range(100):
            newkey = key + '[%d]' % i
            val = Config.get(newkey)
            if val is not None:
                res.append(val)
            else:
                break
        return res

    @staticmethod
    def get_all():
        return Config.all

    @staticmethod
    def get_config(filename, app_id=""):
        if not filename.endswith('.yaml'):
            raise (Exception("Config file must ends with .yaml !!"))

        if filename.startswith('config'):
            if 'test' in filename:
                Config.use_remote_config = True
                Config.config_server_url = CONFIG_SERVER_URL_TEST
                Config.namespace = filename
                Config.cluster = 'test-1'
                Config.mode = 'test'

            else:
                Config.use_remote_config = True
                Config.config_server_url = CONFIG_SERVER_URL_ONLINE
                Config.namespace = filename
                Config.cluster = 'prd8'
                Config.mode = 'online'
                if app_id:
                    Config.app_id=app_id
        else:
            Config.use_remote_config = False
            Config.local_config_file = filename
            Config.mode = 'dev'

        if Config.use_remote_config is False:
            Config.all = Config.get_local_origin()
            return Config.all

        for i in range(10):
            time.sleep(3.0)
            try:
                appname = Config.get("apollo", {}).get("appname", '')
                if not appname:
                    print("get nothing : " + str(i))
                    continue
                elif appname != Config.app_id:
                    raise ValueError("get apollo.appname wrong : ", appname)
                else:
                    print("get apollo.appname : ", appname)
                    Config.all = Config.get_remote_origin().get_all(Config.namespace)
                    return Config.all
            except Exception as e:
                print(e)
                continue
        else:
            raise ValueError("init apollo config wrong : not get apollo.appname at all ! ")


if __name__ == '__main__':
    print('**********************************************************')
    print(Config.get_config("remote_conf_test.yaml"))
    print('**********************************************************')
